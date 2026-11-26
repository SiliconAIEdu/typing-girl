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

class LoginServiceTest {
    /**
     * 失败登录不能创建会话，成功登录绑定认证返回的玩家。
     */
    @Test
    void bindsSessionOnlyAfterAuthentication() {
        SysUserService accounts = mock(SysUserService.class);
        LoginService login = new LoginServiceImpl(accounts);
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(accounts.authenticate("player", "wrong")).thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        assertThrows(ResponseStatusException.class, () -> login.login(new LoginParam("player", "wrong"), request));
        assertNull(request.getSession(false));

        SysSimpleUserDTO player = new SysSimpleUserDTO(17L, "player");
        when(accounts.authenticate("player", "correct")).thenReturn(player);
        var result = login.login(new LoginParam("player", "correct"), request);
        assertEquals(player.getId(), result.getId());
        assertEquals(request.getSession(false).getId(), result.getToken());
        assertEquals(player.getId(), request.getSession(false).getAttribute(LoginConstants.PLAYER_ID));
    }
}
