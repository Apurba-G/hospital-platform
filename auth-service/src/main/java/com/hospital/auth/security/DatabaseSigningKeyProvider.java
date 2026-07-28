package com.hospital.auth.security;

import com.hospital.auth.entity.SigningKey;
import com.hospital.auth.enums.SigningKeyStatus;
import com.hospital.auth.repository.SigningKeyRepository;
import com.hospital.auth.util.PemUtils;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.security.KeyPair;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Database-backed implementation of SigningKeyProvider for managing active and retired RSA signing keys.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseSigningKeyProvider implements SigningKeyProvider {

    private final SigningKeyRepository repository;

    @Value("${app.jwt.auto-generate-key-if-missing:true}")
    private boolean autoGenerateIfMissing;

    @Value("${app.jwt.key-rotation.grace-period-hours:168}")
    private long gracePeriodHours;

    @PostConstruct
    public void ensureActiveKeyExists() {
        Optional<SigningKey> active = repository.findByStatus(SigningKeyStatus.ACTIVE);
        if (active.isPresent()) {
            log.info("Active signing key loaded: kid={}", active.get().getKid());
            return;
        }
        if (!autoGenerateIfMissing) {
            throw new IllegalStateException(
                    "No ACTIVE signing key found in signing_keys and " +
                            "app.jwt.auto-generate-key-if-missing=false. Provision a signing key before starting."
            );
        }
        log.warn("No ACTIVE signing key found - auto-generating initial key for dev/startup.");
        generateAndPersistNewKey();
    }

    @Override
    @Transactional(readOnly = true)
    public ActiveSigningKey getActiveSigningKey() {
        SigningKey sk = repository.findByStatus(SigningKeyStatus.ACTIVE)
                .orElseThrow(() -> new IllegalStateException("No active signing key configured"));
        return new ActiveSigningKey(sk.getKid(), toFullRsaKey(sk));
    }

    @Override
    @Transactional(readOnly = true)
    public JWKSet getPublicJwksForValidation() {
        Instant graceCutoff = Instant.now().minus(gracePeriodHours, ChronoUnit.HOURS);
        List<SigningKey> keys = repository.findByStatusOrRetiredAtAfter(SigningKeyStatus.ACTIVE, graceCutoff);
        List<JWK> publicJwks = keys.stream()
                .map(this::toFullRsaKey)
                .map(RSAKey::toPublicJWK)
                .map(k -> (JWK) k)
                .collect(Collectors.toList());
        return new JWKSet(publicJwks);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RSAKey> getPublicKeyByKid(String kid) {
        return repository.findById(kid)
                .map(this::toFullRsaKey)
                .map(RSAKey::toPublicJWK);
    }

    @Override
    @Transactional
    public ActiveSigningKey rotateKey() {
        repository.findByStatus(SigningKeyStatus.ACTIVE).ifPresent(old -> {
            old.setStatus(SigningKeyStatus.RETIRED);
            old.setRetiredAt(Instant.now());
            repository.save(old);
            log.info("Retired signing key kid={} (valid for validation for {}h)", old.getKid(), gracePeriodHours);
        });
        ActiveSigningKey fresh = generateAndPersistNewKey();
        log.info("Rotated to new active signing key kid={}", fresh.kid());
        return fresh;
    }

    private ActiveSigningKey generateAndPersistNewKey() {
        KeyPair keyPair = PemUtils.generateRsaKeyPair();
        String kid = UUID.randomUUID().toString();

        SigningKey entity = SigningKey.builder()
                .kid(kid)
                .publicKeyPem(PemUtils.publicKeyToPem((RSAPublicKey) keyPair.getPublic()))
                .privateKeyPem(PemUtils.privateKeyToPem((RSAPrivateKey) keyPair.getPrivate()))
                .status(SigningKeyStatus.ACTIVE)
                .build();
        repository.save(entity);

        return new ActiveSigningKey(kid, toFullRsaKey(entity));
    }

    private RSAKey toFullRsaKey(SigningKey sk) {
        RSAPublicKey publicKey = PemUtils.publicKeyFromPem(sk.getPublicKeyPem());
        RSAPrivateKey privateKey = PemUtils.privateKeyFromPem(sk.getPrivateKeyPem());
        return new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyID(sk.getKid())
                .keyUse(KeyUse.SIGNATURE)
                .build();
    }
}