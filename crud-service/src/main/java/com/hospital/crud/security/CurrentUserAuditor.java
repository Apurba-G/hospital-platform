// src/main/java/com/hospital/crud/security/CurrentUserAuditor.java
package com.hospital.crud.security;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;
import java.util.UUID;

public class CurrentUserAuditor implements AuditorAware<UUID> {

    public static final UUID SYSTEM = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @Override
    public Optional<UUID> getCurrentAuditor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return Optional.of(SYSTEM);
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof Jwt jwt) {
            String sub = jwt.getSubject();
            if (sub != null) {
                try {
                    return Optional.of(UUID.fromString(sub));
                } catch (IllegalArgumentException ignored) {
                }
            }
            String userIdClaim = jwt.getClaimAsString("user_id");
            if (userIdClaim != null) {
                try {
                    return Optional.of(UUID.fromString(userIdClaim));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return Optional.of(SYSTEM);
    }
}