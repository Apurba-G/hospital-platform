package com.hospital.auth.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TokenHasherTest {

    @Test
    void generateOpaqueToken_producesUniqueUnpredictableValues() {
        String a = TokenHasher.generateOpaqueToken();
        String b = TokenHasher.generateOpaqueToken();

        assertThat(a).isNotEqualTo(b);
        assertThat(a.length()).isGreaterThanOrEqualTo(48);
    }

    @Test
    void sha256Hex_isDeterministicAndCollisionSafeForDistinctInputs() {
        String token = TokenHasher.generateOpaqueToken();

        assertThat(TokenHasher.sha256Hex(token)).isEqualTo(TokenHasher.sha256Hex(token));
        assertThat(TokenHasher.sha256Hex(token)).isNotEqualTo(TokenHasher.sha256Hex(token + "x"));
        assertThat(TokenHasher.sha256Hex(token)).hasSize(64); // 32 bytes hex-encoded
    }
}