package com.lab.modules.user.service.impl;

import com.lab.constant.LoginConstants;
import com.lab.modules.login.service.LoginAttemptLimiter;
import com.lab.exception.GlobalException;
import com.lab.modules.user.dto.SysSimpleUserDTO;
import com.lab.modules.user.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import com.lab.modules.user.mapper.SysUserMapper;
import com.lab.modules.user.dto.UserAuthenticationDTO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {
    private final LoginAttemptLimiter loginAttemptLimiter;
    private final SysUserMapper sysUserMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    // 未知账号也进行一次 BCrypt 比对，避免通过耗时判断账号是否存在。
    private final String dummyHash = passwordEncoder.encode(UUID.randomUUID().toString());

    /**
     * 通过唯一账号查询玩家，并在归还数据库连接后校验密码。
     */
    public SysSimpleUserDTO authenticate(String username, String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > LoginConstants.BCRYPT_MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        UserAuthenticationDTO credential = sysUserMapper.findCredentials(username);
        String account = credential == null ? username.strip().toLowerCase(java.util.Locale.ROOT) : credential.getUsername();
        String attempt = loginAttemptLimiter.reserve(account);
        String hash = credential == null ? dummyHash : credential.getPasswordHash();
        if (!passwordEncoder.matches(password, hash) || credential == null) {
            throw new GlobalException(HttpStatus.UNAUTHORIZED.value());
        }
        loginAttemptLimiter.releaseSuccessfulAttempt(account, attempt);
        return new SysSimpleUserDTO(credential.getId(), credential.getUsername());
    }

    /**
     * 返回会话对应的公开玩家信息，账号不存在时终止认证。
     */
    public SysSimpleUserDTO getPlayer(long id) {
        return Optional.ofNullable(sysUserMapper.findPlayer(id)).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
