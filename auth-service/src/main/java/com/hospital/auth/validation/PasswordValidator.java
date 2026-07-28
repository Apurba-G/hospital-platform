package com.hospital.auth.validation;

import com.hospital.auth.constant.PasswordConstants;
import com.hospital.auth.exception.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class PasswordValidator {

    private static final Pattern PASSWORD_PATTERN = Pattern.compile(PasswordConstants.PATTERN);

    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }

    public void validateOrThrow(String password) {
        if (!isValid(password)) {
            throw new InvalidRequestException(
                    "Password must be 10-128 characters and include an uppercase letter, "
                            + "a lowercase letter, a digit, and a special character (@#$%^&+=!)");
        }
    }
}