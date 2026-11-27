package com.lab.modules.progress.params;

import com.fasterxml.jackson.databind.node.ObjectNode;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;
import java.util.UUID;
import javax.validation.constraints.*;

import static com.lab.modules.progress.constant.PracticeRules.MAX_LESSONS;

@Schema(description = "按版本保存当前玩家的续练位置与开始次数")
public record DraftParam(UUID baseVersion, @NotNull UUID version,
                         @NotNull @Size(max = MAX_LESSONS) Map<@NotBlank @Size(max = 80) String, @NotNull @Positive Integer> attempts,
                         ObjectNode draft) {
}
