package com.hospital.auth.constant;

public final class ApiConstants {

    private ApiConstants() {}

    public static final String API_BASE = "/api/v1";
    public static final String AUTH_BASE = API_BASE + "/auth";
    public static final String USERS_BASE = API_BASE + "/users";
    public static final String ROLES_BASE = API_BASE + "/roles";
    public static final String PERMISSIONS_BASE = API_BASE + "/permissions";

    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    public static final String DEFAULT_PAGE = "0";
    public static final String DEFAULT_SIZE = "20";
}