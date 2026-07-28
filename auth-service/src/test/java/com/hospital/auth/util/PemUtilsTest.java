package com.hospital.auth.util;

import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import static org.assertj.core.api.Assertions.assertThat;

class PemUtilsTest {

    @Test
    void roundTrip_privateAndPublicKeyThroughPem_preservesKeyMaterial() {
        KeyPair pair = PemUtils.generateRsaKeyPair();

        String privatePem = PemUtils.privateKeyToPem((RSAPrivateKey) pair.getPrivate());
        String publicPem = PemUtils.publicKeyToPem((RSAPublicKey) pair.getPublic());

        RSAPrivateKey recoveredPrivate = PemUtils.privateKeyFromPem(privatePem);
        RSAPublicKey recoveredPublic = PemUtils.publicKeyFromPem(publicPem);

        assertThat(recoveredPrivate.getModulus()).isEqualTo(((RSAPrivateKey) pair.getPrivate()).getModulus());
        assertThat(recoveredPublic.getModulus()).isEqualTo(((RSAPublicKey) pair.getPublic()).getModulus());
    }
}