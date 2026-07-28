package com.hospital.auth.repository;

import com.hospital.auth.entity.User;
import com.hospital.auth.enums.AccountStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByUsername_returnsUserWhenExists() {
        User user = User.builder()
                .username("dr_jones")
                .email("drjones@hospital.com")
                .passwordHash("$2a$10$encodedPasswordHashHere")
                .accountStatus(AccountStatus.ACTIVE)
                .build();

        userRepository.save(user);

        Optional<User> found = userRepository.findByUsername("dr_jones");
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("drjones@hospital.com");
    }

    @Test
    void existsByEmail_returnsTrueWhenEmailRegistered() {
        User user = User.builder()
                .username("nurse_joy")
                .email("joy@hospital.com")
                .passwordHash("$2a$10$encodedPasswordHashHere")
                .accountStatus(AccountStatus.ACTIVE)
                .build();

        userRepository.save(user);

        assertThat(userRepository.existsByEmail("joy@hospital.com")).isTrue();
        assertThat(userRepository.existsByEmail("unknown@hospital.com")).isFalse();
    }
}