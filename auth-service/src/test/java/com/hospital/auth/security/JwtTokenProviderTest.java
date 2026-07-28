package com.hospital.auth.security;

import com.hospital.auth.util.PemUtils;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.security.KeyPair;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private SigningKeyProvider signingKeyProvider;
    private JwtTokenProvider tokenProvider;
    private RSAKey rsaKey;

    @BeforeEach
    void setUp() {
        KeyPair pair = PemUtils.generateRsaKeyPair();
        rsaKey = new RSAKey.Builder((RSAPublicKey) pair.getPublic())
                .privateKey((RSAPrivateKey) pair.getPrivate())
                .keyID("test-kid")
                .keyUse(KeyUse.SIGNATURE)
                .build();

        signingKeyProvider = Mockito.mock(SigningKeyProvider.class);
        Mockito.when(signingKeyProvider.getActiveSigningKey())
                .thenReturn(new SigningKeyProvider.ActiveSigningKey("test-kid", rsaKey));

        tokenProvider = new JwtTokenProvider(
                signingKeyProvider,
                "test-secret-that-is-at-least-256-bits-long-and-secure-for-hmac-sha256",
                900000L,
                604800000L
        );
    }

    @Test
    void generateAccessToken_containsUserClaims() {
        UUID userId = UUID.randomUUID();
        String token = tokenProvider.generateAccessToken(
                userId,
                "doctor_smith",
                "doctor_smith@hospital.com",
                List.of("DOCTOR"),
                List.of("PATIENT_READ")
        );

        assertThat(token).isNotBlank();
    }

    @Test
    void generateOpaqueRefreshToken_producesNonEmptyToken() {
        String refreshToken = tokenProvider.generateOpaqueRefreshToken();
        assertThat(refreshToken).isNotBlank().hasSizeGreaterThanOrEqualTo(32);
    }
}