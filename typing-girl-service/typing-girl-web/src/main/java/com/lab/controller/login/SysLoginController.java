package com.lab.controller.login;

import com.lab.modules.login.dto.LoginDTO;
import com.lab.modules.user.dto.SysSimpleUserDTO;
import com.lab.modules.login.params.LoginParam;
import com.lab.modules.login.service.LoginService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.lab.constant.LoginConstants;
import lombok.RequiredArgsConstructor;
import com.lab.web.domain.Result;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class SysLoginController {
    private final LoginService loginService;

    /**
     * 玩家账号密码登录。
     */
    @Operation(summary = "玩家账号密码登录")
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Result<LoginDTO> login(@Valid @RequestBody LoginParam param, HttpServletRequest request) {
        return Result.successful(loginService.login(param, request));
    }

    /**
     * 查询当前玩家。
     */
    @Operation(summary = "查询当前玩家")
    @SecurityRequirement(name = LoginConstants.TOKEN_HEADER)
    @GetMapping("/me")
    public Result<SysSimpleUserDTO> getCurrentPlayer(@RequestAttribute(LoginConstants.PLAYER_PROFILE) SysSimpleUserDTO player) {
        return Result.successful(player);
    }

    /**
     * 退出玩家会话。
     */
    @Operation(summary = "退出玩家会话")
    @SecurityRequirement(name = LoginConstants.TOKEN_HEADER)
    @PostMapping(value = "/logout", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Result<Void> logout(HttpServletRequest request) {
        loginService.logout(request);
        return Result.successful();
    }
}
