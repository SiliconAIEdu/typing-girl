package com.lab.modules.players.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.lab.base.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("player_account")
public class PlayerAccountEntity extends BaseEntity {
    /** 玩家账号主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 玩家唯一登录名。 */
    private String username;
    /** BCrypt 密码摘要。 */
    private String passwordHash;
}
