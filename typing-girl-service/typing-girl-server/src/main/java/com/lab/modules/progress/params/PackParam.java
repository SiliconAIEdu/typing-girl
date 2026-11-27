package com.lab.modules.progress.params;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "抽卡请求")
public record PackParam(
        @Schema(description = "抽卡操作的唯一编号") @NotNull UUID requestId,
        @Schema(description = "卡包等级") @Min(1) @Max(3) int tier) {
}
