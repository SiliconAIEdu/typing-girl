package com.lab.modules.settings.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
@Schema(description = "玩家账号的练习设置")
public class PlayerSettingsDTO {
    @NotNull
    private Boolean showFingerHints;
    @NotNull
    private Boolean skipKeyboardPrerequisite;
    @NotNull
    private Boolean keySoundEnabled;
    @NotNull
    private Boolean onboardingCompleted;
}
