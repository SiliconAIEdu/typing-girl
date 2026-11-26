package com.lab.constant;

public final class LoginConstants {
    public static final String TOKEN_HEADER = "token";
    public static final String PLAYER_ID = "playerId";

    public static final String ATTEMPT_KEY_PREFIX = "typing-girl:login:attempts:";
    public static final int MAX_ATTEMPTS = 5;
    public static final int ATTEMPT_WINDOW_SECONDS = 300;

    public static final int BCRYPT_MAX_BYTES = 72;
    public static final int USERNAME_MAX_LENGTH = 64;

    private LoginConstants() {
    }
}
