package com.lab.modules.progress.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "一次开包结果")
public record DrawDTO(
        @Schema(description = "操作编号") UUID id,
        @Schema(description = "猫卡编号") String cardId,
        @Schema(description = "钻石花费") int cost,
        @Schema(description = "获得时间") String date) {
}
