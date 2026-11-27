package com.lab.interceptor;

import com.lab.constant.LoginConstants;
import com.lab.modules.players.constant.PlayerAdminApi;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class PlayerAdminInterceptorTest {
    /** 玩家令牌不能授权后台操作，审计身份必须来自通过认证的管理服务。 */
    @Test
    void requiresServiceKeyAndOperator() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(LoginConstants.TOKEN_HEADER, "player-session");
        PlayerAdminInterceptor interceptor = new PlayerAdminInterceptor("service-secret");
        assertThrows(ResponseStatusException.class, () -> interceptor.preHandle(request, null, null));
        request.addHeader(PlayerAdminApi.KEY_HEADER, "service-secret");
        assertThrows(ResponseStatusException.class, () -> new PlayerAdminInterceptor("").preHandle(request, null, null));
        assertThrows(ResponseStatusException.class, () -> interceptor.preHandle(request, null, null));
        request.addHeader(PlayerAdminApi.OPERATOR_HEADER, "7");
        assertTrue(interceptor.preHandle(request, null, null));
        assertEquals(7L, request.getAttribute(LoginConstants.PLAYER_ID));
    }
}
