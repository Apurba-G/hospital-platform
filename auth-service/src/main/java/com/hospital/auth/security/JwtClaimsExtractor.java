package com.hospital.auth.security;

import com.hospital.auth.constant.JwtConstants;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtClaimsExtractor {

    private final JwtTokenValidator jwtTokenValidator;

    public String extractUsername(String token) {
        return jwtTokenValidator.parseClaims(token).getSubject();
    }

    public UUID extractUserId(String token) {
        Claims claims = jwtTokenValidator.parseClaims(token);
        String userIdStr = claims.get(JwtConstants.CLAIM_USER_ID, String.class);
        return userIdStr != null ? UUID.fromString(userIdStr) : null;
    }

    public String extractJti(String token) {
        Claims claims = jwtTokenValidator.parseClaims(token);
        return claims.getId();
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        Claims claims = jwtTokenValidator.parseClaims(token);
        return claims.get(JwtConstants.CLAIM_ROLES, List.class);
    }

    @SuppressWarnings("unchecked")
    public List<String> extractPermissions(String token) {
        Claims claims = jwtTokenValidator.parseClaims(token);
        return claims.get(JwtConstants.CLAIM_PERMISSIONS, List.class);
    }
}