package com.lab.config;

import com.lab.constant.LoginConstants;
import org.springframework.session.web.http.HttpSessionIdResolver;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

@Component
public class TokenHeaderResolver implements HttpSessionIdResolver {

    @Override
    public List<String> resolveSessionIds(HttpServletRequest request) {
        String token = request.getHeader(LoginConstants.TOKEN_HEADER);
        return token == null || token.isBlank() ? List.of() : List.of(token);
    }

    @Override
    public void setSessionId(HttpServletRequest request, HttpServletResponse response, String id) {
        // 登录接口在响应体中返回 token。
    }

    @Override
    public void expireSession(HttpServletRequest request, HttpServletResponse response) {
        // Redis 中的登录记录已失效，客户端自行丢弃 token。
    }
}
