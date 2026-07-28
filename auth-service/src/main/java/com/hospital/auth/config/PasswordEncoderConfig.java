package com.hospital.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Isolated configuration for PasswordEncoder bean.
 * Declaring PasswordEncoder in a dedicated configuration class breaks potential circular
 * dependencies between SecurityConfig, AuthenticationManager, and UserDetailsService.
 */
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt with strength 12 for strong password hashing
        return new BCryptPasswordEncoder(12);
    }
}