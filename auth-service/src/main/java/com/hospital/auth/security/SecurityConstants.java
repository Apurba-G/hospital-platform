package com.hospital.auth.security;

/**
 * Security-package-local constants (header names, filter ordering) kept
 * separate from com.hospital.auth.constant.SecurityConstants.
 */
public final class SecurityConstants {

    private SecurityConstants() {}

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
}