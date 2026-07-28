package com.hospital.auth.mapper;

import com.hospital.auth.dto.response.UserResponse;
import com.hospital.auth.entity.Role;
import com.hospital.auth.entity.User;
import com.hospital.auth.enums.AccountStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        userMapper = new UserMapper();
    }

    @Test
    void toResponse_mapsUserFieldsCorrectly() {
        UUID userId = UUID.randomUUID();
        User user = User.builder()
                .id(userId)
                .username("nurse_clara")
                .email("clara@hospital.org")
                .accountStatus(AccountStatus.ACTIVE)
                .createdAt(Instant.now())
                .roles(Set.of(Role.builder().name("NURSE").build()))
                .build();

        UserResponse response = userMapper.toResponse(user);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(userId);
        assertThat(response.getUsername()).isEqualTo("nurse_clara");
        assertThat(response.getEmail()).isEqualTo("clara@hospital.org");
        assertThat(Objects.toString(response.getAccountStatus())).isEqualTo("ACTIVE");
        assertThat(response.getRoles()).containsExactly("NURSE");
    }
}