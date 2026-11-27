package com.lab.modules.progress.service.impl;

import com.lab.modules.progress.service.TypingProgressService;
import com.lab.modules.progress.service.GameCatalog;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lab.exception.GlobalException;
import com.lab.modules.progress.dto.*;
import com.lab.modules.progress.entity.TypingProgressEntity;
import com.lab.modules.progress.mapper.TypingProgressMapper;
import com.lab.modules.progress.params.*;
import com.lab.util.UserUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

import static com.lab.modules.progress.constant.PracticeRules.*;

@Service
@RequiredArgsConstructor
public class TypingProgressServiceImpl implements TypingProgressService {
    private final TypingProgressMapper typingProgressMapper;
    private final ObjectMapper objectMapper;
    private final GameCatalog gameCatalog;

    /**
     * 读取当前玩家的云存档。
     */
    @Override
    public ProgressDTO load() throws JsonProcessingException {
        TypingProgressEntity entity = typingProgressMapper.selectById(UserUtils.getCurrentUserId());
        return entity == null ? new ProgressDTO() : objectMapper.readValue(entity.getSnapshot(), ProgressDTO.class);
    }

    /**
     * 先锁住玩家，再读取最新存档，避免跨设备覆盖。
     */
    private ProgressDTO lock() throws JsonProcessingException {
        typingProgressMapper.lockPlayer(UserUtils.getCurrentUserId());
        // 加锁后读取，首次写入时得到空进度。
        return load();
    }

    /**
     * 持久化本次操作的所有状态。
     */
    private void persist(ProgressDTO progress) throws JsonProcessingException {
        TypingProgressEntity entity = new TypingProgressEntity();
        entity.setPlayerId(UserUtils.getCurrentUserId());
        entity.setSnapshot(objectMapper.writeValueAsString(progress));
        typingProgressMapper.updateById(entity);
    }

    /**
     * 锁内比较版本，避免旧设备或延迟请求覆盖当前草稿。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UUID saveDraft(DraftParam param) throws JsonProcessingException {
        // 草稿与结算共用玩家锁，已结束的练习不能重新成为草稿。
        ProgressDTO progress = lock();
        if (param.version().equals(progress.getDraftVersion())) {
            return param.version();
        }
        if (!Objects.equals(param.baseVersion(), progress.getDraftVersion())) {
            throw new GlobalException(HttpStatus.CONFLICT.value(), "其他设备已更新练习进度，请刷新后继续");
        }
        if (param.draft() != null) {
            String runId = param.draft().path("runId").asText();
            if (!runId.matches(UUID_PATTERN) || param.draft().toString().length() > MAX_DRAFT_LENGTH || !param.draft().path("tasks").isArray() || param.draft().path("tasks").isEmpty()) {
                throw new GlobalException(HttpStatus.BAD_REQUEST.value(), "练习草稿格式无效");
            }
            com.fasterxml.jackson.databind.JsonNode tasks = param.draft().path("tasks");
            int index = param.draft().path("task").asInt(-1);
            int offset = param.draft().path("offset").asInt(-1);
            if (!tasks.has(index) || !tasks.get(index).path("text").isTextual() || offset < 0 || offset > tasks.get(index).path("text").asText().length() || param.draft().path("finished").asBoolean()) {
                throw new GlobalException(HttpStatus.BAD_REQUEST.value(), "练习位置无效");
            }
            gameCatalog.lesson(param.draft().path("lessonId").asText());
            if (typingProgressMapper.findAward(UserUtils.getCurrentUserId(), runId) != null) {
                throw new GlobalException(HttpStatus.CONFLICT.value(), "本次练习已经结算，请刷新");
            }
        }
        for (Map.Entry<String, Integer> entry : param.attempts().entrySet()) {
            gameCatalog.lesson(entry.getKey());
            progress.getAttempts().merge(entry.getKey(), entry.getValue(), Math::max);
        }
        progress.setDraftVersion(param.version());
        progress.setDraft(param.draft());
        // 将续练状态与已锁定的玩家存档一起保存。
        persist(progress);
        return param.version();
    }

    /**
     * 校验原始计数，并按服务端时间计算首通、每日与准确率奖励。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SettlementDTO settle(RunParam run) throws JsonProcessingException {
        LessonDTO lesson = gameCatalog.lesson(run.lessonId());
        if (run.hintedKeys() > run.correct() || run.bestCombo() > run.correct() || run.errors().values().stream().mapToLong(Integer::longValue).sum() > run.mistakes()) {
            throw new GlobalException(HttpStatus.BAD_REQUEST.value(), "练习计数不一致");
        }
        // 重试使用原奖励，即使该记录已离开最近成绩列表。
        ProgressDTO progress = lock();
        long player = UserUtils.getCurrentUserId();
        String key = run.runId().toString();
        String previous = typingProgressMapper.findAward(player, key);
        if (previous != null) {
            return new SettlementDTO(progress, objectMapper.readValue(previous, AwardDTO.class));
        }
        Instant now = Instant.now();
        String day = now.atZone(GAME_ZONE).toLocalDate().toString();
        int accuracy = Math.round(100f * run.correct() / Math.max(1, run.correct() + run.mistakes()));
        boolean eligible = run.correct() > 0 && run.physical();
        boolean hints = run.hintedKeys() * INDEPENDENT_RATIO > run.correct();
        DailyDTO daily = progress.getDaily().computeIfAbsent(day, ignored -> new DailyDTO(new LinkedHashSet<>(), false));
        int base = 0, precision = 0, first = 0, bonus = 0;
        if (eligible && daily.lessons().add(lesson.id())) {
            int effort = run.correct() * (lesson.ime() ? IME_EFFORT : 1);
            base = Math.clamp(Math.round((float) effort / KEYS_PER_DIAMOND), MIN_REWARD, MAX_REWARD);
            precision = accuracy >= TARGET_ACCURACY ? ACCURACY_BONUS : 0;
            first = progress.getFirst().add(lesson.id()) ? FIRST_BONUS : 0;
            if (!daily.bonus() && daily.lessons().size() >= DAILY_LESSONS) {
                bonus = DAILY_BONUS;
                progress.getDaily().put(day, new DailyDTO(daily.lessons(), true));
            }
        }
        int reward = base + precision + first + bonus;
        AwardDTO award = new AwardDTO(base, precision, first, bonus);
        SkillDTO skill = progress.getSkills().getOrDefault(lesson.id(), new SkillDTO(0, 0, 0));
        int stable = eligible && !hints && accuracy >= TARGET_ACCURACY ? 1 : 0;
        progress.getSkills().put(lesson.id(), new SkillDTO(skill.stable() + stable, Math.max(skill.best(), accuracy), skill.visits() + 1));
        run.errors().forEach((character, count) -> progress.getWeak().merge(character, count, Integer::sum));
        if (lesson.story()) {
            progress.getStorySeen().merge(lesson.id(), 1, Integer::sum);
        }
        progress.setDiamonds(progress.getDiamonds() + reward);
        RecordDTO record = new RecordDTO(run.runId(), lesson.id(), lesson.title(), lesson.kind(), now.toString(), accuracy, Math.round(60f * run.correct() / run.seconds()), run.correct(), run.mistakes(), run.seconds(), run.hintedKeys(), hints, lesson.ime(), run.physical(), true, run.bestCombo(), run.storyTitle(), reward, run.errors());
        progress.getRecords().add(0, record);
        if (progress.getRecords().size() > RECENT_LIMIT) {
            progress.getRecords().remove(RECENT_LIMIT);
        }
        typingProgressMapper.insertRun(player, key, objectMapper.writeValueAsString(record), objectMapper.writeValueAsString(award));
        if (progress.getDraft() != null && key.equals(progress.getDraft().path("runId").asText())) {
            progress.setDraft(null);
            progress.setDraftVersion(UUID.randomUUID());
        }
        // 成绩和余额在同一事务内生效。
        persist(progress);
        return new SettlementDTO(progress, award);
    }

    /**
     * 同一次开包重试返回原记录，扣款及发卡同时提交。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProgressDTO draw(PackParam pack) throws JsonProcessingException {
        // 锁定可花费余额。
        ProgressDTO progress = lock();
        if (progress.getDraws().stream().anyMatch(draw -> draw.id().equals(pack.requestId()))) {
            return progress;
        }
        PoolDTO pool = gameCatalog.pool(pack.tier());
        List<String> choices = pool.cards().stream().filter(id -> !progress.getCards().containsKey(id)).toList();
        if (choices.isEmpty() || progress.getDiamonds() < pool.cost()) {
            throw new GlobalException(HttpStatus.CONFLICT.value(), choices.isEmpty() ? "这个系列已经收集齐啦" : "钻石不足");
        }
        String card = choices.get(ThreadLocalRandom.current().nextInt(choices.size()));
        String date = Instant.now().toString();
        progress.setDiamonds(progress.getDiamonds() - pool.cost());
        progress.getCards().put(card, new CardDTO(date, false));
        progress.getDraws().add(0, new DrawDTO(pack.requestId(), card, pool.cost(), date));
        // 原子保存卡册、余额和抽取记录。
        persist(progress);
        return progress;
    }

    /**
     * 对已拥有的卡片设置收藏或取消收藏。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProgressDTO favorite(FavoriteParam param) throws JsonProcessingException {
        // 读取当前持有状态。
        ProgressDTO progress = lock();
        CardDTO card = progress.getCards().get(param.cardId());
        if (card == null) {
            throw new GlobalException(HttpStatus.BAD_REQUEST.value(), "尚未获得这张卡");
        }
        progress.getCards().put(param.cardId(), new CardDTO(card.date(), param.favorite()));
        // 保存明确的目标状态，重试不会反转收藏。
        persist(progress);
        return progress;
    }

    /**
     * 设置已拥有的陪练猫，空值恢复默认。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProgressDTO companion(CompanionParam param) throws JsonProcessingException {
        // 选择前验证卡片归属。
        ProgressDTO progress = lock();
        if (param.cardId() != null && !progress.getCards().containsKey(param.cardId())) {
            throw new GlobalException(HttpStatus.BAD_REQUEST.value(), "尚未获得这只陪练猫");
        }
        progress.setCompanion(param.cardId());
        // 保存当前陪练猫。
        persist(progress);
        return progress;
    }
}
