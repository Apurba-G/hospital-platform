package com.hospital.auth.bootstrap;

import com.hospital.auth.entity.Permission;
import com.hospital.auth.entity.Role;
import com.hospital.auth.enums.PermissionType;
import com.hospital.auth.enums.RoleType;
import com.hospital.auth.repository.PermissionRepository;
import com.hospital.auth.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class RoleSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        Map<RoleType, Set<PermissionType>> roleDefaults = new EnumMap<>(RoleType.class);
        roleDefaults.put(RoleType.ADMIN, EnumSet.allOf(PermissionType.class));
        roleDefaults.put(RoleType.HR, EnumSet.of(
                PermissionType.EMPLOYEE_READ, PermissionType.EMPLOYEE_WRITE, PermissionType.EMPLOYEE_DELETE,
                PermissionType.USER_READ));
        roleDefaults.put(RoleType.DOCTOR, EnumSet.of(PermissionType.EMPLOYEE_READ));
        roleDefaults.put(RoleType.NURSE, EnumSet.of(PermissionType.EMPLOYEE_READ));
        roleDefaults.put(RoleType.RECEPTIONIST, EnumSet.of(PermissionType.EMPLOYEE_READ));
        roleDefaults.put(RoleType.SYSTEM, EnumSet.allOf(PermissionType.class));

        roleDefaults.forEach((roleType, permissionTypes) -> {
            if (roleRepository.existsByName(roleType.name())) {
                return;
            }
            Set<Permission> permissions = new HashSet<>();
            for (PermissionType pt : permissionTypes) {
                permissionRepository.findByName(pt.name()).ifPresent(permissions::add);
            }
            roleRepository.save(Role.builder()
                    .name(roleType.name())
                    .roleType(roleType)
                    .permissions(permissions)
                    .build());
            log.info("Seeded role '{}' with {} permissions.", roleType.name(), permissions.size());
        });
    }
}