package com.lab.modules.settings.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotNull;

@Schema(description = "玩家账号的练习设置")
public record PlayerSettingsDTO(@NotNull Boolean showFingerHints, @NotNull Boolean skipKeyboardPrerequisite, @NotNull Boolean keySoundEnabled, @NotNull Boolean onboardingCompleted) {}
