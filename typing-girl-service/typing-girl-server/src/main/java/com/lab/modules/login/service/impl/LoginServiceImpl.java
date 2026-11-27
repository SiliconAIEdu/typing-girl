package com.lab.modules.login.service.impl;

import com.lab.modules.login.dto.LoginDTO;
import com.lab.modules.user.dto.SysSimpleUserDTO;
import com.lab.modules.login.params.LoginParam;
import com.lab.util.UserUtils;
import com.lab.modules.user.service.SysUserService;
import com.lab.modules.login.service.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.lab.constant.LoginConstants;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import javax.servlet.http.HttpServletRequest;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {
    private final SysUserService sysUserService;
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 校验玩家凭据并签发随机 token。
     */
    public LoginDTO login(LoginParam param, HttpServletRequest request) {
        SysSimpleUserDTO player = sysUserService.authenticate(param.username(), param.password());
        String token = UUID.randomUUID().toString();
        stringRedisTemplate.opsForValue().set(LoginConstants.TOKEN_KEY_PREFIX + token, Long.toString(player.getId()), LoginConstants.TOKEN_IDLE_TIMEOUT);
        // 切换账号后撤销原 token。
        logout(request);
        return new LoginDTO(player, token);
    }

    /**
     * 根据当前身份读取玩家账号。
     */
    public SysSimpleUserDTO getCurrentPlayer() {
        return sysUserService.getPlayer(UserUtils.getCurrentUserId());
    }

    /**
     * 使当前身份失效，重复退出也可成功。
     */
    public void logout(HttpServletRequest request) {
        String token = request.getHeader(LoginConstants.TOKEN_HEADER);
        if (token != null && !token.isBlank()) {
            stringRedisTemplate.delete(LoginConstants.TOKEN_KEY_PREFIX + token);
        }
    }

    /**
     * 校验请求 token，延长有效期并返回玩家 ID。
     */
    public long authenticateToken(String token) {
        String id = token == null || token.isBlank() ? null : stringRedisTemplate.opsForValue().getAndExpire(LoginConstants.TOKEN_KEY_PREFIX + token, LoginConstants.TOKEN_IDLE_TIMEOUT);
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        long playerId = Long.parseLong(id);
        // 删除或停用账号后，旧令牌也不能继续访问游戏接口。
        sysUserService.getPlayer(playerId);
        return playerId;
    }
}
