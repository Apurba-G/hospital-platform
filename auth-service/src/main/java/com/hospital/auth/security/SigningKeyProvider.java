package com.hospital.auth.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;

import java.util.Optional;

/**
 * Abstraction over RSA signing key management and rotation.
 */
public interface SigningKeyProvider {

    ActiveSigningKey getActiveSigningKey();

    JWKSet getPublicJwksForValidation();

    Optional<RSAKey> getPublicKeyByKid(String kid);

    ActiveSigningKey rotateKey();

    record ActiveSigningKey(String kid, RSAKey rsaKey) {}
}