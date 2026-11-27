package com.lab.modules.progress.dto;

import java.util.*;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Typing Girl 玩家云存档")
public class ProgressDTO {
    @Schema(description = "练习草稿版本")
    private UUID draftVersion;
    @Schema(description = "暂停时的完整练习现场")
    private com.fasterxml.jackson.databind.node.ObjectNode draft;
    @Schema(description = "各课开始次数")
    private Map<String, Integer> attempts = new HashMap<>();
    @Schema(description = "当前钻石")
    private int diamonds;
    @Schema(description = "陪练卡编号")
    private String companion;
    @Schema(description = "最近练习")
    private List<RecordDTO> records = new ArrayList<>();
    @Schema(description = "各课掌握程度")
    private Map<String, SkillDTO> skills = new HashMap<>();
    @Schema(description = "每日完成情况")
    private Map<String, DailyDTO> daily = new HashMap<>();
    @Schema(description = "已首次领奖课程")
    private Set<String> first = new HashSet<>();
    @Schema(description = "拥有的卡片")
    private Map<String, CardDTO> cards = new HashMap<>();
    @Schema(description = "抽卡记录")
    private List<DrawDTO> draws = new ArrayList<>();
    @Schema(description = "累计错键")
    private Map<String, Integer> weak = new HashMap<>();
    @Schema(description = "故事阅读次数")
    private Map<String, Integer> storySeen = new HashMap<>();
}
