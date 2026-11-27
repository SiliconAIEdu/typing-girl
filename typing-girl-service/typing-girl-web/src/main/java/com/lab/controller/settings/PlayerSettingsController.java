package com.lab.controller.settings;

import com.lab.constant.LoginConstants;
import com.lab.modules.settings.dto.PlayerSettingsDTO;
import com.lab.modules.settings.service.PlayerSettingsService;
import com.lab.web.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/settings")
@SecurityRequirement(name = LoginConstants.TOKEN_HEADER)
@RequiredArgsConstructor
public class PlayerSettingsController {
    private final PlayerSettingsService playerSettingsService;

    /**
     * 获取账号设置。
     */
    @Operation(summary = "读取玩家设置")
    @GetMapping
    public Result<PlayerSettingsDTO> load() {
        return Result.successful(playerSettingsService.load());
    }

    /**
     * 导入首次登录设备上的已有设置。
     */
    @Operation(summary = "仅在云端无设置时初始化")
    @PostMapping("/initialize")
    public Result<PlayerSettingsDTO> initialize(@Valid @RequestBody PlayerSettingsDTO settings) {
        return Result.successful(playerSettingsService.save(settings, true));
    }

    /**
     * 保存设置弹窗中的选择。
     */
    @Operation(summary = "保存玩家设置")
    @PostMapping
    public Result<PlayerSettingsDTO> save(@Valid @RequestBody PlayerSettingsDTO settings) {
        return Result.successful(playerSettingsService.save(settings, false));
    }

    /**
     * 同步朗读按钮，但不影响按键音效。
     */
    @Operation(summary = "设置朗读总开关")
    @PostMapping("/read-aloud")
    public Result<PlayerSettingsDTO> setReadAloud(@RequestParam boolean enabled) {
        return Result.successful(playerSettingsService.setReadAloud(enabled));
    }

    /**
     * 在课程入口开启跳过键位课。
     */
    @Operation(summary = "跳过键位课程前置条件")
    @PostMapping("/skip-keyboard")
    public Result<PlayerSettingsDTO> skipKeyboard() {
        return Result.successful(playerSettingsService.skipKeyboard());
    }
}
