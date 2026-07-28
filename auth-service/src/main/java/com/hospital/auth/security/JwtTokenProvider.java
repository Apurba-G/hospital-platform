package com.hospital.auth.security;

import com.hospital.auth.constant.JwtConstants;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.PrivateKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
public class JwtTokenProvider {

    private final SigningKeyProvider signingKeyProvider;
    private final Key hmacKey;
    private final long accessTokenValidityMs;
    private final long refreshTokenValidityMs;

    @Autowired
    public JwtTokenProvider(
            @Nullable SigningKeyProvider signingKeyProvider,
            @Value("${security.jwt.secret:defaultSecretKeyForDevelopmentOnlyMustBeAtLeast32BytesLong!}") String secret,
            @Value("${security.jwt.access-token-validity-ms:900000}") long accessTokenValidityMs,
            @Value("${security.jwt.refresh-token-validity-ms:604800000}") long refreshTokenValidityMs
    ) {
        this.signingKeyProvider = signingKeyProvider;
        this.hmacKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenValidityMs = accessTokenValidityMs;
        this.refreshTokenValidityMs = refreshTokenValidityMs;
    }

    public String generateAccessToken(UUID userId, String username, String email,
                                      List<String> roles, List<String> permissions) {
        Instant now = Instant.now();
        String jti = UUID.randomUUID().toString();

        if (signingKeyProvider != null) {
            try {
                SigningKeyProvider.ActiveSigningKey activeKey = signingKeyProvider.getActiveSigningKey();
                PrivateKey privateKey = activeKey.rsaKey().toPrivateKey();
                return Jwts.builder()
                        .header().keyId(activeKey.kid()).and()
                        .id(jti)
                        .issuer(JwtConstants.ISSUER)
                        .subject(username)
                        .claim(JwtConstants.CLAIM_USER_ID, userId.toString())
                        .claim(JwtConstants.CLAIM_USERNAME, username)
                        .claim(JwtConstants.CLAIM_EMAIL, email)
                        .claim(JwtConstants.CLAIM_ROLES, roles)
                        .claim(JwtConstants.CLAIM_PERMISSIONS, permissions)
                        .claim(JwtConstants.CLAIM_TOKEN_TYPE, "ACCESS")
                        .issuedAt(Date.from(now))
                        .expiration(Date.from(now.plusMillis(accessTokenValidityMs)))
                        .signWith(privateKey)
                        .compact();
            } catch (Exception e) {
                log.warn("Failed to sign token with RSA key from SigningKeyProvider, falling back to HMAC key: {}", e.getMessage());
            }
        }

        return Jwts.builder()
                .id(jti)
                .issuer(JwtConstants.ISSUER)
                .subject(username)
                .claim(JwtConstants.CLAIM_USER_ID, userId.toString())
                .claim(JwtConstants.CLAIM_USERNAME, username)
                .claim(JwtConstants.CLAIM_EMAIL, email)
                .claim(JwtConstants.CLAIM_ROLES, roles)
                .claim(JwtConstants.CLAIM_PERMISSIONS, permissions)
                .claim(JwtConstants.CLAIM_TOKEN_TYPE, "ACCESS")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(accessTokenValidityMs)))
                .signWith(hmacKey)
                .compact();
    }

    public String generateOpaqueRefreshToken() {
        return UUID.randomUUID().toString() + "." + UUID.randomUUID();
    }

    public long getAccessTokenValidityMs() {
        return accessTokenValidityMs;
    }

    public long getRefreshTokenValidityMs() {
        return refreshTokenValidityMs;
    }

    public SecretKey getSigningKeyAsSecretKey() {
        return (SecretKey) hmacKey;
    }
}