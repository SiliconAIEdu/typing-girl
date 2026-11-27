package com.lab.modules.progress.params;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "一次打字练习的原始计数")
public record RunParam(
        @Schema(description = "一次练习的唯一编号，重试复用") @NotNull UUID runId,
        @Schema(description = "课程编号") @NotBlank @Size(max = 80) String lessonId,
        @Schema(description = "正确字符数") @NotNull @Min(0) @Max(100000) Integer correct,
        @Schema(description = "错误按键数") @NotNull @Min(0) @Max(100000) Integer mistakes,
        @Schema(description = "有效练习秒数") @NotNull @Min(1) @Max(604800) Integer seconds,
        @Schema(description = "开启提示时的正确字符数") @NotNull @Min(0) Integer hintedKeys,
        @Schema(description = "是否使用物理输入") @NotNull Boolean physical,
        @Schema(description = "按字符统计的错键数") @NotNull @Size(max = 256) Map<@NotNull @Size(min = 1, max = 16) String, @NotNull @Min(1) @Max(100000) Integer> errors,
        @Schema(description = "最长连续正确数") @Min(0) int bestCombo,
        @Schema(description = "练习篇目") @Size(max = 200) String storyTitle) {
}
