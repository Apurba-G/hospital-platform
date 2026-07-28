package com.hospital.auth.mapper;

import com.hospital.auth.dto.response.PermissionResponse;
import com.hospital.auth.entity.Permission;
import com.hospital.auth.enums.PermissionType;
import org.springframework.stereotype.Component;

@Component
public class PermissionMapper {

    public PermissionResponse toResponse(Permission permission) {
        if (permission == null) {
            return null;
        }
        PermissionType enumType = null;
        if (permission.getPermissionType() != null) {
            try {
                enumType = PermissionType.valueOf(permission.getPermissionType());
            } catch (IllegalArgumentException ignored) {
                // Fallback to null if custom permission string
            }
        }
        return PermissionResponse.builder()
                .id(permission.getId())
                .name(permission.getName())
                .permissionType(enumType)
                .build();
    }
}