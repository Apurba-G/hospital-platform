package com.hospital.auth.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Fast, ephemeral, IP-scoped brute-force throttle preventing credential-stuffing sprays.
 */
@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    private static final String KEY_PREFIX = "login-attempts:ip:";

    private final StringRedisTemplate redisTemplate;

    @Value("${app.security.rate-limit.login.max-attempts-per-window:10}")
    private int maxAttemptsPerWindow;

    @Value("${app.security.rate-limit.login.window-minutes:15}")
    private long windowMinutes;

    public boolean isRateLimited(String clientIp) {
        if (clientIp == null) {
            return false;
        }
        String value = redisTemplate.opsForValue().get(KEY_PREFIX + clientIp);
        return value != null && Long.parseLong(value) >= maxAttemptsPerWindow;
    }

    public void recordAttempt(String clientIp) {
        if (clientIp == null) {
            return;
        }
        String key = KEY_PREFIX + clientIp;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redisTemplate.expire(key, Duration.ofMinutes(windowMinutes));
        }
    }

    public void clearAttempts(String clientIp) {
        if (clientIp != null) {
            redisTemplate.delete(KEY_PREFIX + clientIp);
        }
    }
}