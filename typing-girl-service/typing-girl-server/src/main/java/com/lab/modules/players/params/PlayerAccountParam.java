package com.lab.modules.players.params;

import com.lab.constant.LoginConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import com.lab.modules.players.enums.PlayerStatus;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Schema(description = "玩家账号资料")
public record PlayerAccountParam(
        @Schema(description = "玩家登录名") @NotBlank @Size(max = LoginConstants.USERNAME_MAX_LENGTH) String username,
        @Schema(description = "注册必填，编辑时不传则保留原密码", accessMode = Schema.AccessMode.WRITE_ONLY)
        String password,
        @Schema(description = "玩家昵称") @Size(max = LoginConstants.USERNAME_MAX_LENGTH) String nickname,
        @Schema(description = "联系邮箱") @Email @Size(max = 254) String email,
        @Schema(description = "玩家账号状态") PlayerStatus status) {
    @Override
    public String toString() { return getClass().getSimpleName(); }
}
