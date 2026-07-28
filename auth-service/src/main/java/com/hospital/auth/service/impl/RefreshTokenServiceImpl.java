package com.hospital.auth.service.impl;

import com.hospital.auth.entity.RefreshToken;
import com.hospital.auth.entity.User;
import com.hospital.auth.exception.InvalidTokenException;
import com.hospital.auth.repository.RefreshTokenRepository;
import com.hospital.auth.security.JwtTokenProvider;
import com.hospital.auth.security.RefreshTokenBlocklistService;
import com.hospital.auth.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @Nullable
    private final RefreshTokenBlocklistService refreshTokenBlocklistService;

    @Override
    @Transactional
    public RefreshToken issue(User user) {
        String rawToken = jwtTokenProvider.generateOpaqueRefreshToken();
        String hash = sha256(rawToken);
        Instant expiresAt = Instant.now().plusMillis(jwtTokenProvider.getRefreshTokenValidityMs());

        RefreshToken refreshToken = RefreshToken.builder()
                .userId(user.getId())
                .tokenHash(hash)
                .expiresAt(expiresAt)
                .revoked(false)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RefreshToken> findValidByRawToken(String rawToken) {
        String hash = sha256(rawToken);
        if (refreshTokenBlocklistService != null && refreshTokenBlocklistService.isBlocklisted(hash)) {
            return Optional.empty();
        }
        return refreshTokenRepository.findByTokenHash(hash)
                .filter(RefreshToken::isValid);
    }

    @Override
    @Transactional
    public void revoke(String rawToken) {
        String hash = sha256(rawToken);
        refreshTokenRepository.findByTokenHash(hash).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
            if (refreshTokenBlocklistService != null) {
                refreshTokenBlocklistService.blocklist(hash, token.getExpiresAt());
            }
        });
    }

    @Override
    @Transactional
    public void revokeAllForUser(UUID userId) {
        refreshTokenRepository.revokeAllForUser(userId);
    }

    private String sha256(String value) {
        if (value == null) {
            return "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(value.getBytes());
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new InvalidTokenException("Unable to process token");
        }
    }
}