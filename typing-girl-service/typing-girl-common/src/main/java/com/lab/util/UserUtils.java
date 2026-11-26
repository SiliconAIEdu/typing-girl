package com.lab.util;

import com.lab.constant.LoginConstants;
import org.springframework.http.HttpStatus;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Objects;

public final class UserUtils {
    private UserUtils() {
    }

    /**
     * 仅在凭据验证成功后调用，切换身份时丢弃旧会话。
     */
    public static String bindAuthenticatedUser(HttpServletRequest request, Long playerId) {
        Objects.requireNonNull(playerId);
        HttpSession previous = request.getSession(false);
        if (previous != null) {
            previous.invalidate();
        }
        HttpSession session = request.getSession();
        session.setAttribute(LoginConstants.PLAYER_ID, playerId);
        return session.getId();
    }

    /**
     * 从 Spring Session 已解析的当前请求会话中取得玩家 ID。
     */
    public static long getCurrentUserId() {
        // 鉴权入口要求存在登录玩家。
        Long playerId = getCurrentUserIdOrNull();
        if (playerId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return playerId;
    }

    /**
     * 获取可选的审计身份，后台线程和未登录请求返回空。
     */
    public static Long getCurrentUserIdOrNull() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servlet) {
            HttpSession session = servlet.getRequest().getSession(false);
            if (session != null && session.getAttribute(LoginConstants.PLAYER_ID) instanceof Long playerId) {
                return playerId;
            }
        }
        return null;
    }
}
