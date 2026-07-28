// src/main/java/com/hospital/crud/security/RevocationCheckServiceImpl.java
package com.hospital.crud.service.impl;

import com.hospital.crud.service.RevocationCheckService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RevocationCheckServiceImpl implements RevocationCheckService {

    private final StringRedisTemplate redisTemplate;

    public RevocationCheckServiceImpl(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean isRevoked(UUID userId) {
        if (userId == null) return false;
        Boolean exists = redisTemplate.hasKey("revoked:user:" + userId);
        return Boolean.TRUE.equals(exists);
    }
}