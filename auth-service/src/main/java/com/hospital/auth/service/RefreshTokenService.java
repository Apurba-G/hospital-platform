package com.hospital.auth.service;

import com.hospital.auth.entity.RefreshToken;
import com.hospital.auth.entity.User;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenService {

    RefreshToken issue(User user);

    Optional<RefreshToken> findValidByRawToken(String rawToken);

    void revoke(String rawToken);

    void revokeAllForUser(UUID userId);
}