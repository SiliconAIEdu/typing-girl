package com.lab.modules.login.dto;

import com.lab.modules.user.dto.SysSimpleUserDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@lombok.Setter
@lombok.NoArgsConstructor
@Schema(description = "登录成功的玩家及其访问令牌")
public class LoginDTO extends SysSimpleUserDTO {
    /**
     * 调用受保护接口时放入 token 请求头的原始令牌。
     */
    @Schema(description = "调用受保护接口时放入 token 请求头的原始令牌")
    private String token;

    public LoginDTO(SysSimpleUserDTO player, String token) {
        super(player.getId(), player.getUsername(), player.getNickname());
        this.token = token;
    }
}
