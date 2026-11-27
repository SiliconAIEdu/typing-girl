package com.lab.controller.progress;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.lab.constant.LoginConstants;
import com.lab.modules.progress.dto.*;
import com.lab.modules.progress.params.*;
import com.lab.modules.progress.service.TypingProgressService;
import com.lab.web.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/progress")
@SecurityRequirement(name = LoginConstants.TOKEN_HEADER)
@RequiredArgsConstructor
public class TypingProgressController {
    private final TypingProgressService typingProgressService;

    /**
     * 读取云存档。
     */
    @Operation(summary = "读取云存档")
    @GetMapping
    public Result<ProgressDTO> load() throws JsonProcessingException {
        return Result.successful(typingProgressService.load());
    }

    /**
     * 保存当前账号的练习草稿。
     */
    @Operation(summary = "保存练习草稿及开始次数")
    @PostMapping("/draft")
    public Result<java.util.UUID> saveDraft(@Valid @RequestBody DraftParam param) throws JsonProcessingException {
        return Result.successful(typingProgressService.saveDraft(param));
    }

    /**
     * 结算一次练习。
     */
    @Operation(summary = "结算一次练习")
    @PostMapping("/runs")
    public Result<SettlementDTO> settle(@Valid @RequestBody RunParam param) throws JsonProcessingException {
        return Result.successful(typingProgressService.settle(param));
    }

    /**
     * 打开猫卡包。
     */
    @Operation(summary = "打开猫卡包")
    @PostMapping("/draws")
    public Result<ProgressDTO> draw(@Valid @RequestBody PackParam param) throws JsonProcessingException {
        return Result.successful(typingProgressService.draw(param));
    }

    /**
     * 设置卡片收藏。
     */
    @Operation(summary = "设置卡片收藏")
    @PostMapping("/favorite")
    public Result<ProgressDTO> favorite(@Valid @RequestBody FavoriteParam param) throws JsonProcessingException {
        return Result.successful(typingProgressService.favorite(param));
    }

    /**
     * 选择陪练猫。
     */
    @Operation(summary = "选择陪练猫")
    @PostMapping("/companion")
    public Result<ProgressDTO> companion(@Valid @RequestBody CompanionParam param) throws JsonProcessingException {
        return Result.successful(typingProgressService.companion(param));
    }
}
