package com.lab.modules.progress.params;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "卡片收藏选择")
public record FavoriteParam(
        @Schema(description = "已获得的卡片编号") @NotBlank @Size(max = 32) String cardId,
        @Schema(description = "是否收藏") @NotNull Boolean favorite) {
}
