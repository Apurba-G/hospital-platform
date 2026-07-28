package com.hospital.auth.service;

import com.hospital.auth.dto.response.LoginResponse;

public interface AuthService {

    LoginResponse login(String username, String rawPassword, String clientIp);

    LoginResponse refresh(String rawRefreshToken);

    void logout(String rawRefreshToken);
}