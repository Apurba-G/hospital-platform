package com.hospital.auth.service.impl;

import com.hospital.auth.entity.User;
import com.hospital.auth.exception.InvalidTokenException;
import com.hospital.auth.security.SigningKeyProvider;
import com.hospital.auth.service.JwtService;
import com.hospital.auth.service.TokenRevocationService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtServiceImpl implements JwtService {

    private final SigningKeyProvider signingKeyProvider;

    @Nullable
    private final TokenRevocationService tokenRevocationService;

    @Value("${app.jwt.issuer:hospital-auth-service}")
    private String issuer;

    @Value("${app.jwt.access-token-ttl-seconds:900}")
    private long accessTokenTtlSeconds;

    @Override
    public String generateAccessToken(User user) {
        SigningKeyProvider.ActiveSigningKey activeKey = signingKeyProvider.getActiveSigningKey();
        Instant now = Instant.now();

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer)
                .subject(user.getId().toString())
                .claim("username", user.getUsername())
                .claim("roles", List.copyOf(user.roleNames()))
                .claim("permissions", List.copyOf(user.permissionNames()))
                .jwtID(UUID.randomUUID().toString())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(accessTokenTtlSeconds)))
                .build();

        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256)
                .keyID(activeKey.kid())
                .type(JOSEObjectType.JWT)
                .build();

        SignedJWT signedJWT = new SignedJWT(header, claims);
        try {
            signedJWT.sign(new RSASSASigner(activeKey.rsaKey().toRSAPrivateKey()));
        } catch (JOSEException e) {
            throw new IllegalStateException("Failed to sign access token", e);
        }
        return signedJWT.serialize();
    }

    @Override
    public DecodedAccessToken validateAndParse(String token) {
        SignedJWT signedJWT;
        try {
            signedJWT = SignedJWT.parse(token);
        } catch (ParseException e) {
            throw new InvalidTokenException("Malformed access token");
        }

        String kid = signedJWT.getHeader().getKeyID();
        if (kid == null) {
            throw new InvalidTokenException("Access token missing key id (kid)");
        }

        Optional<RSAKey> publicKey = signingKeyProvider.getPublicKeyByKid(kid);
        if (publicKey.isEmpty()) {
            throw new InvalidTokenException("Unknown signing key: " + kid);
        }

        try {
            RSASSAVerifier verifier = new RSASSAVerifier(publicKey.get().toRSAPublicKey());
            if (!signedJWT.verify(verifier)) {
                throw new InvalidTokenException("Access token signature verification failed");
            }
        } catch (JOSEException e) {
            throw new InvalidTokenException("Access token signature verification failed");
        }

        JWTClaimsSet claims;
        try {
            claims = signedJWT.getJWTClaimsSet();
        } catch (ParseException e) {
            throw new InvalidTokenException("Malformed access token claims");
        }

        if (!issuer.equals(claims.getIssuer())) {
            throw new InvalidTokenException("Unexpected token issuer");
        }

        Instant expiresAt = claims.getExpirationTime().toInstant();
        if (expiresAt.isBefore(Instant.now())) {
            throw new InvalidTokenException("Access token expired");
        }

        try {
            UUID userId = UUID.fromString(claims.getSubject());
            String jti = claims.getJWTID();

            // v3 Architecture Fix #2 — Check shared Redis denylist for user or token revocation
            if (tokenRevocationService != null) {
                if (tokenRevocationService.isRevoked(userId) || (jti != null && tokenRevocationService.isTokenRevoked(jti))) {
                    throw new InvalidTokenException("Access token has been revoked");
                }
            }

            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) claims.getClaim("roles");
            @SuppressWarnings("unchecked")
            List<String> permissions = (List<String>) claims.getClaim("permissions");

            return new DecodedAccessToken(
                    userId,
                    (String) claims.getClaim("username"),
                    Set.copyOf(roles == null ? List.of() : roles),
                    Set.copyOf(permissions == null ? List.of() : permissions),
                    jti,
                    expiresAt
            );
        } catch (InvalidTokenException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidTokenException("Malformed access token claims");
        }
    }
}