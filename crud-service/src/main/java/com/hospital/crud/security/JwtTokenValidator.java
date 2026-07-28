// src/main/java/com/hospital/crud/security/JwtTokenValidator.java
package com.hospital.crud.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class JwtTokenValidator {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenValidator.class);

    private final JwtDecoder jwtDecoder;

    public JwtTokenValidator(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    public Jwt validate(String bearerToken) {
        if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
            return null;
        }
        String token = bearerToken.substring(7);
        try {
            Jwt jwt = jwtDecoder.decode(token);
            if (isExpired(jwt)) {
                log.debug("[JWT] Token expired for subject {}", jwt.getSubject());
                return null;
            }
            return jwt;
        } catch (JwtException ex) {
            log.debug("[JWT] Token validation failed: {}", ex.getMessage());
            return null;
        }
    }

    public boolean isValid(String bearerToken) {
        return validate(bearerToken) != null;
    }

    private boolean isExpired(Jwt jwt) {
        Instant expiry = jwt.getExpiresAt();
        return expiry != null && expiry.isBefore(Instant.now());
    }
}