package com.lab.modules.login.service;

import com.lab.modules.login.service.impl.LoginServiceImpl;
import com.lab.constant.LoginConstants;
import com.lab.modules.login.params.LoginParam;
import com.lab.modules.user.dto.SysSimpleUserDTO;
import com.lab.modules.user.service.SysUserService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

class LoginServiceTest {
    /**
     * 失败登录不能签发 token，成功登录绑定已验证的玩家。
     */
    @Test
    void issuesTokenOnlyAfterAuthentication() {
        SysUserService accounts = mock(SysUserService.class);
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ValueOperations<String, String> values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        LoginService login = new LoginServiceImpl(accounts, redis);
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(accounts.authenticate("player", "wrong")).thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        assertThrows(ResponseStatusException.class, () -> login.login(new LoginParam("player", "wrong"), request));
        verifyNoInteractions(values);

        SysSimpleUserDTO player = new SysSimpleUserDTO(17L, "player");
        when(accounts.authenticate("player", "correct")).thenReturn(player);
        var result = login.login(new LoginParam("player", "correct"), request);
        assertEquals(player.getId(), result.getId());
        String key = LoginConstants.TOKEN_KEY_PREFIX + result.getToken();
        verify(values).set(key, "17", LoginConstants.TOKEN_IDLE_TIMEOUT);
        when(values.getAndExpire(key, LoginConstants.TOKEN_IDLE_TIMEOUT)).thenReturn("17", (String) null);
        assertEquals(17L, login.authenticateToken(result.getToken()));
        request.addHeader(LoginConstants.TOKEN_HEADER, result.getToken());
        login.logout(request);
        verify(redis).delete(key);
        assertEquals(HttpStatus.UNAUTHORIZED, assertThrows(ResponseStatusException.class, () -> login.authenticateToken(result.getToken())).getStatus());
        assertNull(request.getSession(false));
    }
}
