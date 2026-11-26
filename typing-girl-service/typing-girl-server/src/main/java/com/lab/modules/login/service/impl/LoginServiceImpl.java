package com.lab.modules.login.service.impl;

import com.lab.modules.login.dto.LoginDTO;
import com.lab.modules.user.dto.SysSimpleUserDTO;
import com.lab.modules.login.params.LoginParam;
import com.lab.util.UserUtils;
import com.lab.modules.user.service.SysUserService;
import com.lab.modules.login.service.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@Service
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {
    private final SysUserService sysUserService;

    /**
     * 校验玩家凭据并建立新会话。
     */
    public LoginDTO login(LoginParam param, HttpServletRequest request) {
        SysSimpleUserDTO player = sysUserService.authenticate(param.username(), param.password());
        return new LoginDTO(player, UserUtils.bindAuthenticatedUser(request, player.getId()));
    }

    /**
     * 根据当前会话读取玩家账号。
     */
    public SysSimpleUserDTO getCurrentPlayer() {
        return sysUserService.getPlayer(UserUtils.getCurrentUserId());
    }

    /**
     * 使当前会话失效，重复退出也可成功。
     */
    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
