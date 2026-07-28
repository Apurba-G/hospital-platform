package com.hospital.auth.service.impl;

import com.hospital.auth.entity.RefreshToken;
import com.hospital.auth.exception.InvalidTokenException;
import com.hospital.auth.repository.RefreshTokenRepository;
import com.hospital.auth.security.RefreshTokenBlocklistService;
import com.hospital.auth.service.TokenService;
import com.hospital.auth.util.TokenHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenBlocklistService blocklistService;

    @Value("${app.jwt.refresh-token-ttl-seconds:604800}")
    private long refreshTokenTtlSeconds;

    @Override
    @Transactional
    public IssuedRefreshToken issueRefreshToken(UUID userId) {
        String rawToken = TokenHasher.generateOpaqueToken();
        Instant expiresAt = Instant.now().plusSeconds(refreshTokenTtlSeconds);

        refreshTokenRepository.save(RefreshToken.builder()
                .userId(userId)
                .tokenHash(TokenHasher.sha256Hex(rawToken))
                .expiresAt(expiresAt)
                .build());

        return new IssuedRefreshToken(rawToken, expiresAt);
    }

    @Override
    @Transactional
    public ValidatedRefreshToken validateAndRotate(String rawToken) {
        String hash = TokenHasher.sha256Hex(rawToken);

        if (blocklistService.isBlocklisted(hash)) {
            throw new InvalidTokenException("Refresh token has been revoked");
        }

        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new InvalidTokenException("Refresh token not recognized"));

        if (!existing.isValid()) {
            throw new InvalidTokenException("Refresh token is expired or already revoked");
        }

        existing.setRevoked(true);
        refreshTokenRepository.save(existing);
        blocklistService.blocklist(hash, existing.getExpiresAt());

        IssuedRefreshToken fresh = issueRefreshToken(existing.getUserId());
        return new ValidatedRefreshToken(existing.getUserId(), fresh.rawToken(), fresh.expiresAt());
    }

    @Override
    @Transactional
    public void revoke(String rawToken) {
        String hash = TokenHasher.sha256Hex(rawToken);
        refreshTokenRepository.findByTokenHash(hash).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
            blocklistService.blocklist(hash, rt.getExpiresAt());
        });
    }

    @Override
    @Transactional
    public void revokeAllForUser(UUID userId) {
        List<RefreshToken> active = refreshTokenRepository.findByUserIdAndRevokedFalse(userId);
        for (RefreshToken rt : active) {
            blocklistService.blocklist(rt.getTokenHash(), rt.getExpiresAt());
        }
        refreshTokenRepository.revokeAllForUser(userId);
    }
}