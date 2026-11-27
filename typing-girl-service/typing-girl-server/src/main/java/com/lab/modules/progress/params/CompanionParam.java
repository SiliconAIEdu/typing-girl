package com.lab.modules.progress.params;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "陪练猫选择")
public record CompanionParam(
        @Schema(description = "已获得的猫卡编号，留空使用默认 Luna") @Size(max = 32) String cardId) {
}
