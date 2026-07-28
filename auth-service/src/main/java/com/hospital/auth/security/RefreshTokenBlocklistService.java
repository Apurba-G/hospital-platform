package com.hospital.auth.security;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/**
 * Fast Redis denylist accelerator for refresh token revocation.
 */
@Service
@RequiredArgsConstructor
public class RefreshTokenBlocklistService {

    private static final String KEY_PREFIX = "revoked-refresh-token:";

    private final StringRedisTemplate redisTemplate;

    public void blocklist(String tokenHash, Instant expiresAt) {
        if (tokenHash == null || expiresAt == null) {
            return;
        }
        long ttlSeconds = Math.max(1, expiresAt.getEpochSecond() - Instant.now().getEpochSecond());
        redisTemplate.opsForValue().set(KEY_PREFIX + tokenHash, "revoked", Duration.ofSeconds(ttlSeconds));
    }

    public boolean isBlocklisted(String tokenHash) {
        if (tokenHash == null) {
            return false;
        }
        return Boolean.TRUE.equals(redisTemplate.hasKey(KEY_PREFIX + tokenHash));
    }
}