package com.lab.modules.login.service;

import com.lab.modules.login.params.LoginParam;
import com.lab.modules.login.dto.LoginDTO;
import com.lab.modules.user.dto.SysSimpleUserDTO;

import javax.servlet.http.HttpServletRequest;

public interface LoginService {
    /**
     * 验证账号密码并签发 token。
     */
    LoginDTO login(LoginParam param, HttpServletRequest request);

    /**
     * 校验 token 并返回对应玩家 ID。
     */
    long authenticateToken(String token);

    /**
     * 获取当前登录玩家。
     */
    SysSimpleUserDTO getCurrentPlayer();

    /**
     * 撤销当前 token。
     */
    void logout(HttpServletRequest request);
}
