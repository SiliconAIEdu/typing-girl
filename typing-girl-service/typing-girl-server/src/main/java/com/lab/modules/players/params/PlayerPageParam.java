package com.lab.modules.players.params;

import com.lab.constant.LoginConstants;
import com.lab.modules.players.enums.PlayerStatus;
import com.lab.web.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.Size;

@Getter
@Setter
@Schema(description = "玩家账号分页查询条件")
public class PlayerPageParam extends PageParam {
    @Schema(description = "用户名包含") @Size(max = LoginConstants.USERNAME_MAX_LENGTH)
    private String username;
    @Schema(description = "昵称包含") @Size(max = LoginConstants.USERNAME_MAX_LENGTH)
    private String nickname;
    @Schema(description = "邮箱包含") @Size(max = 254)
    private String email;
    @Schema(description = "用户状态")
    private PlayerStatus status;
}
