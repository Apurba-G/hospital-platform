// src/main/java/com/hospital/crud/client/AuthServiceClient.java
package com.hospital.crud.client;

import com.hospital.crud.dto.response.UserProfileResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

/**
 * The one synchronous cross-service call crud-service makes.
 * Used only when the JWT's claims aren't enough — e.g. the caller needs
 * the user's *current* account status rather than what was true when the
 * token was issued.
 */
@FeignClient(name = "auth-service", url = "${services.auth.base-url:}")
public interface AuthServiceClient {

    @GetMapping("/api/v1/users/{userId}")
    UserProfileResponse getUserProfile(
            @PathVariable("userId") UUID userId,
            @RequestHeader("Authorization") String bearerToken
    );
}