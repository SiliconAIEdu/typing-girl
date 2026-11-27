package com.lab.modules.players.params;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.*;
import java.util.List;

@Schema(description = "删除选中的玩家账号")
public record PlayerDeleteParam(@NotEmpty @Size(max = 200) List<@NotNull @Positive Long> ids) {
}
