package com.hospital.auth.service.impl;

import com.hospital.auth.service.TokenRevocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenRevocationServiceImpl implements TokenRevocationService {

    private static final String REVOKED_USER_PREFIX = "revoked:user:";
    private static final String REVOKED_JTI_PREFIX = "revoked:jti:";

    private final StringRedisTemplate redisTemplate;

    @Override
    public void revokeUserSessions(UUID userId, Duration ttl) {
        if (userId == null) return;
        String key = REVOKED_USER_PREFIX + userId;
        redisTemplate.opsForValue().set(key, "true", ttl != null ? ttl : Duration.ofHours(24));
        log.info("Revoked all sessions for user {}", userId);
    }

    @Override
    public void revokeToken(String jti, Duration ttl) {
        if (jti == null || jti.isBlank()) return;
        String key = REVOKED_JTI_PREFIX + jti;
        redisTemplate.opsForValue().set(key, "true", ttl != null ? ttl : Duration.ofHours(24));
        log.info("Revoked token jti {}", jti);
    }

    @Override
    public boolean isRevoked(UUID userId) {
        if (userId == null) return false;
        String key = REVOKED_USER_PREFIX + userId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    @Override
    public boolean isTokenRevoked(String jti) {
        if (jti == null || jti.isBlank()) return false;
        String key = REVOKED_JTI_PREFIX + jti;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}