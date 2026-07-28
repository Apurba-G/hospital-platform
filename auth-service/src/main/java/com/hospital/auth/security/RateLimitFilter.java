package com.hospital.auth.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.auth.constant.RateLimitConstants;
import com.hospital.auth.dto.response.ErrorResponse;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Per-IP token-bucket throttling for authentication endpoints.
 */
@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;

    private final ConcurrentMap<String, Bucket> loginBuckets = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Bucket> forgotPasswordBuckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        String clientKey = resolveClientKey(request);

        Bucket bucket = null;
        if (path.endsWith("/auth/login") || path.endsWith("/login")) {
            bucket = loginBuckets.computeIfAbsent(clientKey, k -> newBucket(
                    RateLimitConstants.LOGIN_MAX_ATTEMPTS_PER_WINDOW,
                    Duration.ofMinutes(RateLimitConstants.LOGIN_WINDOW_MINUTES)));
        } else if (path.contains("/auth/password-reset/request") || path.endsWith("/auth/forgot-password")) {
            bucket = forgotPasswordBuckets.computeIfAbsent(clientKey, k -> newBucket(
                    RateLimitConstants.FORGOT_PASSWORD_MAX_ATTEMPTS_PER_WINDOW,
                    Duration.ofMinutes(RateLimitConstants.FORGOT_PASSWORD_WINDOW_MINUTES)));
        }

        if (bucket != null && !bucket.tryConsume(1)) {
            response.setStatus(429);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            ErrorResponse body = ErrorResponse.of("RATE_LIMIT_EXCEEDED",
                    "Too many requests. Please try again later.", path);
            response.getWriter().write(objectMapper.writeValueAsString(body));
            return;
        }

        filterChain.doFilter(request, response);
    }

    private Bucket newBucket(int capacity, Duration window) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(capacity)
                .refillIntervally(capacity, window)
                .build();
        return Bucket.builder().addLimit(limit).build();
    }

    private String resolveClientKey(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "127.0.0.1";
    }
}