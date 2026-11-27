package com.lab.modules.login.service;

public interface LoginAttemptLimiter {
    /**
     * 为本次登录占用一次尝试额度，返回用于成功后释放的标识。
     */
    String reserve(String username);

    /**
     * 登录成功后释放此次尝试占用的额度。
     */
    void releaseSuccessfulAttempt(String username, String attempt);
}
