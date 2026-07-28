package com.hospital.auth.controller;

import com.hospital.auth.security.SigningKeyProvider;
import com.nimbusds.jose.jwk.JWKSet;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Public key distribution point. crud-service (and any other resource server)
 * polls this instead of hardcoding a public key, so key rotation propagates
 * platform-wide without redeploying microservices.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "JWKS", description = "Public signing key distribution")
public class JwksController {

    private final SigningKeyProvider signingKeyProvider;

    @Value("${app.jwt.jwks-cache-control:max-age=3600, public}")
    private String cacheControl;

    @Operation(summary = "Get JWKS public keys", description = "Exposes public JSON Web Keys for resource servers (crud-service) to validate JWT signatures.")
    @GetMapping(value = "/.well-known/jwks.json", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> jwks() {
        JWKSet jwkSet = signingKeyProvider.getPublicJwksForValidation();
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, cacheControl)
                .body(jwkSet.toJSONObject());
    }
}