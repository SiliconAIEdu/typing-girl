package com.lab.modules.progress.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "已获得的猫卡")
public record CardDTO(
        @Schema(description = "获得时间") String date,
        @Schema(description = "收藏状态") boolean favorite) {
}
