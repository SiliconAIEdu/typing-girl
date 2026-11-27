package com.lab.modules.progress.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "练习奖励")
public record AwardDTO(
        @Schema(description = "基础钻石") int base,
        @Schema(description = "准确率奖励") int accuracy,
        @Schema(description = "首次完成奖励") int first,
        @Schema(description = "每日目标奖励") int daily) {
}
