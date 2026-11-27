package com.lab.interceptor;

import com.lab.constant.LoginConstants;
import com.lab.modules.players.constant.PlayerAdminApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class PlayerAdminInterceptor implements HandlerInterceptor {
    private final byte[] serviceKey;

    /** 未配置服务密钥时拒绝所有后台调用。 */
    public PlayerAdminInterceptor(@Value("${campus.service-key:}") String key) {
        serviceKey = key.isBlank() ? new byte[0] : key.getBytes(StandardCharsets.UTF_8);
    }

    /** 服务认证成功后才信任转发的管理员 ID，用于写入审计字段。 */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String supplied = request.getHeader(PlayerAdminApi.KEY_HEADER);
        if (serviceKey.length == 0 || supplied == null
                || !MessageDigest.isEqual(serviceKey, supplied.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        long operator = org.apache.commons.lang3.math.NumberUtils.toLong(request.getHeader(PlayerAdminApi.OPERATOR_HEADER));
        if (operator <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        request.setAttribute(LoginConstants.PLAYER_ID, operator);
        return true;
    }
}
