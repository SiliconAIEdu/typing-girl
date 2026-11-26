package com.lab.modules.login.params;

import com.lab.constant.LoginConstants;
import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 登录凭据。
 *
 * @param username 玩家账号
 * @param password 待验证的明文密码
 */
@Schema(description = "玩家登录凭据")
public record LoginParam(
        @Schema(description = "玩家账号，最多64个字符") @NotBlank @Size(max = LoginConstants.USERNAME_MAX_LENGTH) String username,
        @Schema(description = "玩家密码", accessMode = Schema.AccessMode.WRITE_ONLY) @NotBlank String password) {

    /**
     * 避免日志输出凭据。
     */
    @Override
    public String toString() {
        return LoginParam.class.getSimpleName();
    }
}
