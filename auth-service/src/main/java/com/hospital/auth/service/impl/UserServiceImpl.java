package com.hospital.auth.service.impl;

import com.hospital.auth.dto.response.UserProfileResponse;
import com.hospital.auth.entity.Role;
import com.hospital.auth.entity.User;
import com.hospital.auth.enums.AccountStatus;
import com.hospital.auth.event.model.EmployeeOnboardedPayload;
import com.hospital.auth.event.publisher.UserEventPublisher;
import com.hospital.auth.exception.DuplicateResourceException;
import com.hospital.auth.exception.ResourceNotFoundException;
import com.hospital.auth.repository.RoleRepository;
import com.hospital.auth.repository.UserRepository;
import com.hospital.auth.service.TokenService;
import com.hospital.auth.service.UserService;
import com.hospital.auth.util.TokenHasher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final UserEventPublisher userEventPublisher;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User with id " + userId + " not found"));

        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                List.copyOf(user.roleNames()),
                user.getAccountStatus() != null ? user.getAccountStatus().name() : null
        );
    }

    @Override
    @Transactional
    public void deactivateUser(UUID userId, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User with id " + userId + " not found"));

        user.setAccountStatus(AccountStatus.DEACTIVATED);
        userRepository.save(user);

        // Immediate session termination via token revocation
        tokenService.revokeAllForUser(userId);

        // Transactional outbox event trigger (v3 Fix #1)
        userEventPublisher.publishUserDeactivated(userId, reason);

        log.info("User {} deactivated (reason={})", userId, reason);
    }

    @Override
    @Transactional
    public User createPendingUserFromOnboarding(EmployeeOnboardedPayload payload) {
        if (payload == null || payload.email() == null) {
            throw new IllegalArgumentException("Onboarding payload and email must not be null");
        }

        if (userRepository.existsByEmail(payload.email())) {
            throw new DuplicateResourceException("A user with email " + payload.email() + " already exists");
        }

        String username = generateUniqueUsername(payload.email());

        Set<Role> roles = new HashSet<>();
        if (payload.suggestedRole() != null) {
            roleRepository.findByName(payload.suggestedRole()).ifPresentOrElse(
                    roles::add,
                    () -> log.warn("Onboarding suggested unknown role '{}' for employeeId={} - creating user with no role",
                            payload.suggestedRole(), payload.employeeId())
            );
        }

        String placeholderHash = passwordEncoder.encode(TokenHasher.generateOpaqueToken());

        User user = User.builder()
                .username(username)
                .email(payload.email())
                .passwordHash(placeholderHash)
                .accountStatus(AccountStatus.PENDING_ACTIVATION)
                .roles(roles)
                .build();

        return userRepository.save(user);
    }

    private String generateUniqueUsername(String email) {
        String base = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
        base = base.replaceAll("[^a-zA-Z0-9._-]", "").toLowerCase();
        if (base.isBlank()) {
            base = "user";
        }

        String candidate = base;
        int suffix = 1;
        while (userRepository.existsByUsername(candidate)) {
            candidate = base + suffix;
            suffix++;
        }
        return candidate;
    }
}