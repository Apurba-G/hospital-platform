// src/main/java/com/hospital/crud/config/ResilienceConfig.java
package com.hospital.crud.config;

import com.hospital.crud.client.AuthServiceClient;
import com.hospital.crud.dto.response.UserProfileResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ResilienceConfig {

    private static final Logger log = LoggerFactory.getLogger(ResilienceConfig.class);

    private final AuthServiceClient authServiceClient;

    public ResilienceConfig(AuthServiceClient authServiceClient) {
        this.authServiceClient = authServiceClient;
    }

    @CircuitBreaker(name = "authService", fallbackMethod = "fallbackUserProfile")
    @Retry(name = "authService")
    public UserProfileResponse fetchUserProfile(UUID userId, String bearerToken) {
        return authServiceClient.getUserProfile(userId, bearerToken);
    }

    private UserProfileResponse fallbackUserProfile(UUID userId, String bearerToken, Throwable ex) {
        log.warn("[Resilience] auth-service unavailable for userId {} — using fallback. Cause: {}",
                userId, ex.getMessage());
        return UserProfileResponse.unknown(userId);
    }
}