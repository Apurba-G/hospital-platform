package com.hospital.auth.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordValidatorTest {

    private final PasswordValidator validator = new PasswordValidator();

    @Test
    void validPasswordPasses() {
        assertTrue(validator.isValid("Str0ng!Passw0rd"));
    }

    @Test
    void tooShortPasswordFails() {
        assertFalse(validator.isValid("Sh0rt!"));
    }

    @Test
    void missingSpecialCharFails() {
        assertFalse(validator.isValid("NoSpecialChar123"));
    }

    @Test
    void nullPasswordFails() {
        assertFalse(validator.isValid(null));
    }
}