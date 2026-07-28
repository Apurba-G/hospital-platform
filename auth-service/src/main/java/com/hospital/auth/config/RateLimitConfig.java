package com.hospital.auth.config;

import com.hospital.auth.constant.RateLimitConstants;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Refill;
import lombok.Getter;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Central place for bucket definitions used by RateLimitFilter (login /
 * forgot-password throttling) and LoginAttemptService (account lockout).
 */
@Getter
@Configuration
public class RateLimitConfig {

    public Bandwidth loginBandwidth() {
        return Bandwidth.classic(
                RateLimitConstants.LOGIN_MAX_ATTEMPTS_PER_WINDOW,
                Refill.intervally(RateLimitConstants.LOGIN_MAX_ATTEMPTS_PER_WINDOW,
                        Duration.ofMinutes(RateLimitConstants.LOGIN_WINDOW_MINUTES)));
    }

    public Bandwidth forgotPasswordBandwidth() {
        return Bandwidth.classic(
                RateLimitConstants.FORGOT_PASSWORD_MAX_ATTEMPTS_PER_WINDOW,
                Refill.intervally(RateLimitConstants.FORGOT_PASSWORD_MAX_ATTEMPTS_PER_WINDOW,
                        Duration.ofMinutes(RateLimitConstants.FORGOT_PASSWORD_WINDOW_MINUTES)));
    }
}