package com.lab.modules.progress.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.lab.modules.progress.dto.ProgressDTO;
import com.lab.modules.progress.dto.SettlementDTO;
import com.lab.modules.progress.params.*;

import java.util.UUID;

public interface TypingProgressService {
    /**
     * 读取当前玩家的云存档。
     */
    ProgressDTO load() throws JsonProcessingException;

    /**
     * 锁内比较版本，避免旧设备或延迟请求覆盖当前草稿。
     */
    UUID saveDraft(DraftParam param) throws JsonProcessingException;

    /**
     * 校验原始计数，并按服务端时间计算首通、每日与准确率奖励。
     */
    SettlementDTO settle(RunParam run) throws JsonProcessingException;

    /**
     * 同一次开包重试返回原记录，扣款及发卡同时提交。
     */
    ProgressDTO draw(PackParam pack) throws JsonProcessingException;

    /**
     * 对已拥有的卡片设置收藏或取消收藏。
     */
    ProgressDTO favorite(FavoriteParam param) throws JsonProcessingException;

    /**
     * 设置已拥有的陪练猫，空值恢复默认。
     */
    ProgressDTO companion(CompanionParam param) throws JsonProcessingException;
}
