package com.lab.modules.progress.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "当日奖励进度")
public record DailyDTO(
        @Schema(description = "当日已领奖课程") Set<String> lessons,
        @Schema(description = "已领取三课奖励") boolean bonus) {
}
