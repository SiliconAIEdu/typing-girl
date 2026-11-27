package com.lab.modules.progress.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "服务端卡池规则")
public record PoolDTO(@Schema(description = "卡池等级") int tier, @Schema(description = "抽卡钻石价格") int cost,
                      @Schema(description = "该池可获得的卡片") List<String> cards) {
}
