package com.lab.modules.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "已认证玩家")
public class SysSimpleUserDTO {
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

    /** 玩家在游戏内展示的昵称。 */
    @Schema(description = "玩家昵称")
    private String nickname;
}
