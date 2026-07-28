package com.hospital.auth.mapper;

import com.hospital.auth.dto.response.UserResponse;
import com.hospital.auth.entity.Role;
import com.hospital.auth.entity.User;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.stream.Collectors;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        LocalDateTime createdAt = user.getCreatedAt() != null ?
                LocalDateTime.ofInstant(user.getCreatedAt(), ZoneId.systemDefault()) : null;
        LocalDateTime updatedAt = user.getUpdatedAt() != null ?
                LocalDateTime.ofInstant(user.getUpdatedAt(), ZoneId.systemDefault()) : null;

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .accountStatus(user.getAccountStatus())
                .roles(user.getRoles() != null ?
                        user.getRoles().stream().map(Role::getName).collect(Collectors.toList()) :
                        Collections.emptyList())
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();
    }
}