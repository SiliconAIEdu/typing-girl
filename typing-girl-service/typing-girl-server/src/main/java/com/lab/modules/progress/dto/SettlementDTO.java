package com.lab.modules.progress.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "练习结算结果")
public record SettlementDTO(
        @Schema(description = "玩家进度") ProgressDTO progress,
        @Schema(description = "本次练习奖励明细") AwardDTO award) {
}
