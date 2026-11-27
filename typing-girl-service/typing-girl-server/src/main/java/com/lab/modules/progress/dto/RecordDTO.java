package com.lab.modules.progress.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "练习成绩")
public record RecordDTO(
        @Schema(description = "练习编号") UUID runId,
        @Schema(description = "课程编号") String lessonId,
        @Schema(description = "课程标题") String title,
        @Schema(description = "课程类别") String kind,
        @Schema(description = "结算时间") String date,
        @Schema(description = "准确率百分比") int accuracy,
        @Schema(description = "每分钟字符数") int cpm,
        @Schema(description = "正确字符数") int correct,
        @Schema(description = "错键数") int mistakes,
        @Schema(description = "有效秒数") int seconds,
        @Schema(description = "使用提示的字符数") int hintedKeys,
        @Schema(description = "提示比例超过五分之一") boolean hints,
        @Schema(description = "中文输入") boolean ime,
        @Schema(description = "物理输入") boolean physical,
        @Schema(description = "已完成") boolean finished,
        @Schema(description = "最长连击") int bestCombo,
        @Schema(description = "篇目") String storyTitle,
        @Schema(description = "奖励钻石") int reward,
        @Schema(description = "错键分布") Map<String, Integer> errors) {
}
