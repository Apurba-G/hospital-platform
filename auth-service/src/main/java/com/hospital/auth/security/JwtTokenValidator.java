package com.hospital.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class JwtTokenValidator {

    private final JwtTokenProvider jwtTokenProvider;
    private final SigningKeyProvider signingKeyProvider;

    @Autowired
    public JwtTokenValidator(
            JwtTokenProvider jwtTokenProvider,
            @Nullable SigningKeyProvider signingKeyProvider
    ) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.signingKeyProvider = signingKeyProvider;
    }

    public boolean isValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.debug("JWT expired: {}", e.getMessage());
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("JWT invalid: {}", e.getMessage());
            return false;
        }
    }

    public Claims parseClaims(String token) {
        if (signingKeyProvider != null) {
            try {
                return Jwts.parser()
                        .keyLocator(header -> {
                            String kid = (String) header.get("kid");
                            if (kid != null) {
                                return signingKeyProvider.getPublicKeyByKid(kid)
                                        .map(rsaKey -> {
                                            try {
                                                return (java.security.Key) rsaKey.toPublicKey();
                                            } catch (Exception e) {
                                                return jwtTokenProvider.getSigningKeyAsSecretKey();
                                            }
                                        })
                                        .orElse(jwtTokenProvider.getSigningKeyAsSecretKey());
                            }
                            return jwtTokenProvider.getSigningKeyAsSecretKey();
                        })
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();
            } catch (ExpiredJwtException | IllegalArgumentException e) {
                throw e;
            } catch (Exception e) {
                log.debug("RSA key resolution failed, trying fallback HMAC verification: {}", e.getMessage());
            }
        }

        return Jwts.parser()
                .verifyWith(jwtTokenProvider.getSigningKeyAsSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}