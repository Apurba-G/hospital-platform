package com.hospital.auth.validation;

import com.hospital.auth.exception.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class UsernameValidator {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,100}$");

    public boolean isValid(String username) {
        return username != null && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public void validateOrThrow(String username) {
        if (!isValid(username)) {
            throw new InvalidRequestException("Invalid username format: " + username);
        }
    }
}