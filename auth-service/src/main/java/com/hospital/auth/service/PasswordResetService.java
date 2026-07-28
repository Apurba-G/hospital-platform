package com.hospital.auth.service;

import com.hospital.auth.dto.request.ForgotPasswordRequest;
import com.hospital.auth.dto.request.ResetPasswordRequest;
import com.hospital.auth.dto.response.PasswordResponse;

public interface PasswordResetService {

    void requestReset(ForgotPasswordRequest request);

    PasswordResponse reset(ResetPasswordRequest request);
}