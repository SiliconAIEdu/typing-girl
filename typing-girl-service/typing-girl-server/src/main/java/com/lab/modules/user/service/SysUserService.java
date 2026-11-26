package com.lab.modules.user.service;

import com.lab.modules.user.dto.SysSimpleUserDTO;

public interface SysUserService {
    /**
     * 验证账号密码并返回公开玩家信息。
     */
    SysSimpleUserDTO authenticate(String username, String password);

    /**
     * 按主键读取公开玩家信息。
     */
    SysSimpleUserDTO getPlayer(long id);
}
