package com.lab.modules.players.dto;

import com.lab.modules.players.enums.PlayerStatus;
import lombok.Getter;
import lombok.Setter;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "玩家管理列表记录")
@Getter
@Setter
public class PlayerAccountDTO {
    private long id;
    private String username;
    private String nickname;
    private String email;
    private PlayerStatus status;
}
