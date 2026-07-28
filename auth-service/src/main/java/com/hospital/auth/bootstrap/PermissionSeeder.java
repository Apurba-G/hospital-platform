package com.hospital.auth.bootstrap;

import com.hospital.auth.entity.Permission;
import com.hospital.auth.enums.PermissionType;
import com.hospital.auth.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seeds default system permissions on application startup.
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class PermissionSeeder implements CommandLineRunner {

    private final PermissionRepository permissionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        seedPermission("EMPLOYEE_READ", PermissionType.STANDARD);
        seedPermission("EMPLOYEE_WRITE", PermissionType.STANDARD);
        seedPermission("EMPLOYEE_DELETE", PermissionType.STANDARD);
        seedPermission("USER_READ", PermissionType.ADMIN);
        seedPermission("USER_WRITE", PermissionType.ADMIN);
        seedPermission("USER_DEACTIVATE", PermissionType.ADMIN);
        seedPermission("ROLE_MANAGE", PermissionType.ADMIN);
        seedPermission("SERVICE_INTROSPECT", PermissionType.SERVICE);
    }

    private void seedPermission(String name, PermissionType type) {
        if (!permissionRepository.existsByName(name)) {
            Permission permission = Permission.builder()
                    .name(name)
                    .permissionType(type)
                    .build();
            permissionRepository.save(permission);
            log.info("Seeded permission: {} ({})", name, type);
        }
    }
}