package com.lab.util;

import com.lab.constant.LoginConstants;
import org.springframework.http.HttpStatus;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;


public final class UserUtils {
    private UserUtils() {
    }

    /**
     * 读取拦截器已验证的玩家 ID。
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
            Object identity = servlet.getRequest().getAttribute(LoginConstants.PLAYER_ID);
            if (identity instanceof Long playerId) {
                return playerId;
            }
        }
        return null;
    }
}
