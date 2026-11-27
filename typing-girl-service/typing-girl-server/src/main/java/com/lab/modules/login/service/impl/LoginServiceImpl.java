package com.lab.modules.login.service.impl;

import com.lab.constant.LoginConstants;
import com.lab.modules.login.dto.LoginDTO;
import com.lab.modules.login.params.LoginParam;
import com.lab.modules.login.service.LoginService;
import com.lab.modules.user.dto.SysSimpleUserDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import javax.servlet.http.HttpServletRequest;
import java.time.Duration;

@lombok.extern.slf4j.Slf4j
@Service
public class LoginServiceImpl implements LoginService {
    private static final String GAME_AUTH_PATH = "/internal/games/typing-girl/auth";
    private static final String SERVICE_KEY_HEADER = "X-Campus-Service-Key";
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(8);
    private final RestTemplate restTemplate;

    /** 仅在服务端向平台传递游戏凭据。 */
    public LoginServiceImpl(RestTemplateBuilder builder, @Value("${campus.platform-url:http://127.0.0.1:9310/lucky-campus-platform}") String platformUrl, @Value("${campus.service-key:}") String key) {
        restTemplate = builder.rootUri(platformUrl + GAME_AUTH_PATH).defaultHeader(SERVICE_KEY_HEADER, key).setConnectTimeout(CONNECT_TIMEOUT).setReadTimeout(READ_TIMEOUT).build();
    }

    @Override
    public LoginDTO login(LoginParam param, HttpServletRequest request) {
        // 登录成功后平台撤销当前游戏的旧令牌。
        return exchange("/login", HttpMethod.POST, request.getHeader(LoginConstants.TOKEN_HEADER), param, LoginDTO.class);
    }

    @Override
    public SysSimpleUserDTO authenticateToken(String token) {
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        // 每次鉴权获取有效玩家，平台删除立即生效。
        return exchange("/me", HttpMethod.GET, token, null, SysSimpleUserDTO.class);
    }

    @Override
    public void logout(HttpServletRequest request) {
        // 仅撤销请求携带的游戏令牌。
        exchange("/logout", HttpMethod.POST, request.getHeader(LoginConstants.TOKEN_HEADER), null, Void.class);
    }

    private <T> T exchange(String path, HttpMethod method, String token, Object body, Class<T> type) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) {
            headers.set(LoginConstants.TOKEN_HEADER, token);
        }
        try {
            return restTemplate.exchange(path, method, new HttpEntity<>(body, headers), type).getBody();
        } catch (HttpStatusCodeException exception) {
            log.error("平台鉴权请求失败，状态码 {}", exception.getRawStatusCode(), exception);
            throw new ResponseStatusException(exception.getStatusCode());
        }
    }
}
