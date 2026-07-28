package com.hospital.auth.security;

import com.hospital.auth.exception.InvalidTokenException;
import com.hospital.auth.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            String token = header.substring(BEARER_PREFIX.length());
            try {
                JwtService.DecodedAccessToken claims = jwtService.validateAndParse(token);

                List<GrantedAuthority> authorities = new ArrayList<>();
                if (claims.roles() != null) {
                    claims.roles().forEach(r -> {
                        String roleName = r.startsWith("ROLE_") ? r : "ROLE_" + r;
                        authorities.add(new SimpleGrantedAuthority(roleName));
                    });
                }
                if (claims.permissions() != null) {
                    claims.permissions().forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));
                }

                CustomUserPrincipal principal = new CustomUserPrincipal(
                        claims.userId(), claims.username(), claims.roles(), claims.permissions()
                );

                var authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (InvalidTokenException e) {
                log.debug("Rejected access token: {}", e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}