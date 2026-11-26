package com.lab.modules.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "认证查询结果")
public class UserAuthenticationDTO {
    /**
     * 玩家唯一标识。
     */
    @Schema(description = "玩家唯一标识")
    private long id;

    /**
     * 玩家登录账号。
     */
    @Schema(description = "玩家登录账号")
    private String username;

    /**
     * 用于校验密码的 BCrypt 摘要。
     */
    @Schema(description = "BCrypt 摘要", hidden = true)
    private String passwordHash;
}
