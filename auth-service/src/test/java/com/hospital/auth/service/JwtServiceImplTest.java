package com.hospital.auth.service;

import com.hospital.auth.entity.Permission;
import com.hospital.auth.entity.Role;
import com.hospital.auth.entity.User;
import com.hospital.auth.exception.InvalidTokenException;
import com.hospital.auth.security.SigningKeyProvider;
import com.hospital.auth.service.impl.JwtServiceImpl;
import com.hospital.auth.util.PemUtils;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.KeyPair;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceImplTest {

    private SigningKeyProvider signingKeyProvider;
    private JwtServiceImpl jwtService;
    private RSAKey activeKey;

    @BeforeEach
    void setUp() {
        KeyPair pair = PemUtils.generateRsaKeyPair();
        activeKey = new RSAKey.Builder((RSAPublicKey) pair.getPublic())
                .privateKey((RSAPrivateKey) pair.getPrivate())
                .keyID("test-kid-1")
                .keyUse(KeyUse.SIGNATURE)
                .build();

        signingKeyProvider = Mockito.mock(SigningKeyProvider.class);
        Mockito.when(signingKeyProvider.getActiveSigningKey())
                .thenReturn(new SigningKeyProvider.ActiveSigningKey("test-kid-1", activeKey));
        Mockito.when(signingKeyProvider.getPublicKeyByKid("test-kid-1"))
                .thenReturn(Optional.of(activeKey.toPublicJWK()));

        jwtService = new JwtServiceImpl(signingKeyProvider, null);
        ReflectionTestUtils.setField(jwtService, "issuer", "hospital-auth-service");
        ReflectionTestUtils.setField(jwtService, "accessTokenTtlSeconds", 900L);
    }

    @Test
    void generateAndValidate_roundTripsClaimsCorrectly() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .username("j.doe")
                .roles(Set.of(roleWith("NURSE", "EMPLOYEE_READ")))
                .build();

        String token = jwtService.generateAccessToken(user);
        JwtService.DecodedAccessToken decoded = jwtService.validateAndParse(token);

        assertThat(decoded.userId()).isEqualTo(user.getId());
        assertThat(decoded.username()).isEqualTo("j.doe");
        assertThat(decoded.roles()).containsExactly("NURSE");
        assertThat(decoded.permissions()).containsExactly("EMPLOYEE_READ");
    }

    @Test
    void validate_rejectsTokenSignedByUnknownKey() {
        Mockito.when(signingKeyProvider.getPublicKeyByKid("test-kid-1")).thenReturn(Optional.empty());

        User user = User.builder().id(UUID.randomUUID()).username("j.doe").roles(Set.of()).build();
        String token = jwtService.generateAccessToken(user);

        assertThatThrownBy(() -> jwtService.validateAndParse(token))
                .isInstanceOf(InvalidTokenException.class);
    }

    private Role roleWith(String roleName, String permissionName) {
        return Role.builder()
                .name(roleName)
                .permissions(Set.of(Permission.builder().name(permissionName).build()))
                .build();
    }
}