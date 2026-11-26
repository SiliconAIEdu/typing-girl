package com.lab.modules.login.service;

import com.lab.modules.login.params.LoginParam;
import com.lab.modules.login.dto.LoginDTO;
import com.lab.modules.user.dto.SysSimpleUserDTO;

import javax.servlet.http.HttpServletRequest;

public interface LoginService {
    /**
     * 验证账号密码并建立会话。
     */
    LoginDTO login(LoginParam param, HttpServletRequest request);

    /**
     * 获取当前登录玩家。
     */
    SysSimpleUserDTO getCurrentPlayer();

    /**
     * 注销当前会话。
     */
    void logout(HttpServletRequest request);
}
