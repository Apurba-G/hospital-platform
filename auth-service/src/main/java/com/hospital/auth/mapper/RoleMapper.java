package com.hospital.auth.mapper;

import com.hospital.auth.dto.response.RoleResponse;
import com.hospital.auth.entity.Permission;
import com.hospital.auth.entity.Role;
import com.hospital.auth.enums.RoleType;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
public class RoleMapper {

    public RoleResponse toResponse(Role role) {
        if (role == null) {
            return null;
        }
        RoleType enumType = null;
        if (role.getRoleType() != null) {
            try {
                enumType = RoleType.valueOf(role.getRoleType());
            } catch (IllegalArgumentException ignored) {
                // Fallback if custom string
            }
        }
        return RoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .roleType(enumType)
                .permissions(role.getPermissions() != null ?
                        role.getPermissions().stream().map(Permission::getName).collect(Collectors.toList()) :
                        Collections.emptyList())
                .build();
    }
}