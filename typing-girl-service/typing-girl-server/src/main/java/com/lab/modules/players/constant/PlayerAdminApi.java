package com.lab.modules.players.constant;


public final class PlayerAdminApi {
    public static final String INTERNAL = "/api/internal/players";
    public static final String ADMIN = "/api/players";
    public static final String KEY_HEADER = "X-Campus-Service-Key";
    public static final String OPERATOR_HEADER = "X-Campus-Admin-Id";
    public static final String DELETE = "/delete";
    public static final String PAGE = "/page";
    public static final String REGISTER = "/register";
    public static final String UPDATE = "/{id}";
    public static final int MIN_PASSWORD_LENGTH = 8;
    private PlayerAdminApi() {}
}
