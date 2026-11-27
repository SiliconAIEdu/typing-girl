package com.lab.interceptor;

import com.lab.constant.LoginConstants;
import com.lab.modules.login.service.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {
    private final LoginService loginService;

    /**
     * 在业务处理前验证 token，并记录本次请求的玩家。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        com.lab.modules.user.dto.SysSimpleUserDTO player = loginService.authenticateToken(request.getHeader(LoginConstants.TOKEN_HEADER));
        request.setAttribute(LoginConstants.PLAYER_ID, player.getId());
        request.setAttribute(LoginConstants.PLAYER_PROFILE, player);
        return true;
    }
}
