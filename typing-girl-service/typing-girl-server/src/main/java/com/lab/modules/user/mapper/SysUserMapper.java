package com.lab.modules.user.mapper;

import com.lab.modules.user.dto.SysSimpleUserDTO;
import com.lab.modules.user.dto.UserAuthenticationDTO;
import org.apache.ibatis.annotations.Select;

public interface SysUserMapper {
    /**
     * 使用账号唯一索引读取登录校验所需字段。
     */
    @Select("SELECT id, username, password_hash FROM player_account WHERE username = #{username}")
    UserAuthenticationDTO findCredentials(String username);

    /**
     * 读取公开玩家资料。
     */
    @Select("SELECT id, username FROM player_account WHERE id = #{id}")
    SysSimpleUserDTO findPlayer(long id);
}
