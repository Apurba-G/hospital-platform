package com.hospital.auth.mapper;

import com.hospital.auth.dto.response.JwtResponse;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenMapper {

    public JwtResponse toJwtResponse(String accessToken, String refreshToken, long expiresIn) {
        return JwtResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .build();
    }
}