// src/main/java/com/hospital/crud/security/JwtAuthenticationFilter.java
package com.hospital.crud.security;

import com.hospital.crud.service.RevocationCheckService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenValidator           jwtTokenValidator;
    private final JwtClaimsConverter          jwtClaimsConverter;
    private final RevocationCheckService revocationCheckService; // NEW v3 dependency
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    public JwtAuthenticationFilter(
            JwtTokenValidator jwtTokenValidator,
            JwtClaimsConverter jwtClaimsConverter,
            RevocationCheckService revocationCheckService,
            JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint
    ) {
        this.jwtTokenValidator           = jwtTokenValidator;
        this.jwtClaimsConverter          = jwtClaimsConverter;
        this.revocationCheckService      = revocationCheckService;
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            Jwt jwt = jwtTokenValidator.validate(authHeader);

            if (jwt != null) {
                UUID userId = extractUserId(jwt);

                // FIX #2: Shared Redis Denylist Check
                if (userId != null && revocationCheckService.isRevoked(userId)) {
                    logger.warn("Rejecting request for revoked user: " + userId);
                    jwtAuthenticationEntryPoint.commence(
                            request,
                            response,
                            new InsufficientAuthenticationException("Access token has been revoked")
                    );
                    return; // Terminate filter chain immediately
                }

                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    Authentication auth = jwtClaimsConverter.convert(jwt);
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/actuator/health") || path.startsWith("/actuator/info");
    }

    private UUID extractUserId(Jwt jwt) {
        String sub = jwt.getSubject();
        if (sub != null) {
            try {
                return UUID.fromString(sub);
            } catch (IllegalArgumentException ignored) {
            }
        }
        String userIdClaim = jwt.getClaimAsString("user_id");
        if (userIdClaim != null) {
            try {
                return UUID.fromString(userIdClaim);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return null;
    }
}