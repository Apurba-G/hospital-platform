package com.hospital.auth.bootstrap;

import com.hospital.auth.entity.PasswordHistory;
import com.hospital.auth.entity.Role;
import com.hospital.auth.entity.User;
import com.hospital.auth.enums.AccountStatus;
import com.hospital.auth.enums.RoleType;
import com.hospital.auth.repository.PasswordHistoryRepository;
import com.hospital.auth.repository.RoleRepository;
import com.hospital.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Seeds a single break-glass ADMIN account on first boot, using credentials
 * supplied via environment/application config (never hardcoded). No-op if
 * that username already exists.
 */
@Slf4j // <--- Correct Lombok SLF4J Annotation
@Component
@Order(3)
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordHistoryRepository passwordHistoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin.username:}")
    private String adminUsername;

    @Value("${app.bootstrap.admin.email:}")
    private String adminEmail;

    @Value("${app.bootstrap.admin.password:}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(String... args) {
        if (adminUsername == null || adminUsername.isBlank()
                || adminPassword == null || adminPassword.isBlank()) {
            log.info("No bootstrap admin credentials configured; skipping AdminSeeder.");
            return;
        }
        if (userRepository.existsByUsername(adminUsername)) {
            return;
        }

        Role adminRole = roleRepository.findByName(RoleType.ADMIN.name())
                .orElseThrow(() -> new IllegalStateException("ADMIN role not seeded yet"));

        String hash = passwordEncoder.encode(adminPassword);
        User admin = User.builder()
                .username(adminUsername)
                .email(adminEmail)
                .passwordHash(hash)
                .accountStatus(AccountStatus.ACTIVE)
                .roles(Set.of(adminRole))
                .build();

        User saved = userRepository.save(admin);
        passwordHistoryRepository.save(PasswordHistory.builder()
                .userId(saved.getId())
                .passwordHash(hash)
                .build());

        log.info("Bootstrap admin account '{}' created.", adminUsername);
    }
}