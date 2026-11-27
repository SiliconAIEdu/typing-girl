package com.lab.modules.login.service.impl;

import com.lab.constant.LoginConstants;
import com.lab.modules.login.service.LoginAttemptLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoginAttemptLimiterImpl implements LoginAttemptLimiter {
    private static final RedisScript<Boolean> RESERVE = RedisScript.of(
            new ClassPathResource("redis/reserve_login_attempt.lua"), Boolean.class);
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * {@inheritDoc}
     */
    @Override
    public String reserve(String username) {
        String attempt = UUID.randomUUID().toString();
        Boolean allowed = stringRedisTemplate.execute(RESERVE, List.of(LoginConstants.ATTEMPT_KEY_PREFIX + username),
                String.valueOf(LoginConstants.MAX_ATTEMPTS), String.valueOf(LoginConstants.ATTEMPT_WINDOW_SECONDS), attempt);
        if (!Boolean.TRUE.equals(allowed)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        }
        return attempt;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void releaseSuccessfulAttempt(String username, String attempt) {
        stringRedisTemplate.opsForZSet().remove(LoginConstants.ATTEMPT_KEY_PREFIX + username, attempt);
    }
}
