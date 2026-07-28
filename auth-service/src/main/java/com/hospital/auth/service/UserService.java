package com.hospital.auth.service;

import com.hospital.auth.dto.response.UserProfileResponse;
import com.hospital.auth.entity.User;
import com.hospital.auth.event.model.EmployeeOnboardedPayload;

import java.util.UUID;

public interface UserService {

    UserProfileResponse getUserProfile(UUID userId);

    void deactivateUser(UUID userId, String reason);

    User createPendingUserFromOnboarding(EmployeeOnboardedPayload payload);
}