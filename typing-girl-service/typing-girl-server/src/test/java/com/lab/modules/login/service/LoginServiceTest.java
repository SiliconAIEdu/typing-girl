package com.lab.modules.login.service;

import com.lab.modules.login.service.impl.LoginServiceImpl;
import com.lab.constant.LoginConstants;
import com.lab.modules.login.params.LoginParam;
import com.lab.modules.login.dto.LoginDTO;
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
        SysUserService sysUserService = mock(SysUserService.class);
        StringRedisTemplate stringRedisTemplate = mock(StringRedisTemplate.class);
        ValueOperations<String, String> valueOperations = mock(ValueOperations.class);
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        LoginService loginService = new LoginServiceImpl(sysUserService, stringRedisTemplate);
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(sysUserService.authenticate("player", "wrong")).thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        assertThrows(ResponseStatusException.class, () -> loginService.login(new LoginParam("player", "wrong"), request));
        verifyNoInteractions(valueOperations);

        SysSimpleUserDTO player = new SysSimpleUserDTO(17L, "player");
        when(sysUserService.authenticate("player", "correct")).thenReturn(player);
        LoginDTO result = loginService.login(new LoginParam("player", "correct"), request);
        assertEquals(player.getId(), result.getId());
        String key = LoginConstants.TOKEN_KEY_PREFIX + result.getToken();
        verify(valueOperations).set(key, "17", LoginConstants.TOKEN_IDLE_TIMEOUT);
        when(valueOperations.getAndExpire(key, LoginConstants.TOKEN_IDLE_TIMEOUT)).thenReturn("17", "17", (String) null);
        assertEquals(17L, loginService.authenticateToken(result.getToken()));
        when(sysUserService.getPlayer(17L)).thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        assertEquals(HttpStatus.UNAUTHORIZED, assertThrows(ResponseStatusException.class, () -> loginService.authenticateToken(result.getToken())).getStatus());
        request.addHeader(LoginConstants.TOKEN_HEADER, result.getToken());
        loginService.logout(request);
        verify(stringRedisTemplate).delete(key);
        assertEquals(HttpStatus.UNAUTHORIZED, assertThrows(ResponseStatusException.class, () -> loginService.authenticateToken(result.getToken())).getStatus());
        assertNull(request.getSession(false));
    }
}
