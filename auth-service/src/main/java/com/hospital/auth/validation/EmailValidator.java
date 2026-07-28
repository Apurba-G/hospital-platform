package com.hospital.auth.validation;

import com.hospital.auth.exception.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class EmailValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public boolean isValid(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public void validateOrThrow(String email) {
        if (!isValid(email)) {
            throw new InvalidRequestException("Invalid email format: " + email);
        }
    }
}