// src/main/java/com/hospital/crud/config/JpaConfig.java
package com.hospital.crud.config;

import com.hospital.crud.security.CurrentUserAuditor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.UUID;

@Configuration
@EnableJpaRepositories(basePackages = "com.hospital.crud.repository")
public class JpaConfig {

    // Bean name "auditorProvider" matches AuditConfig's @EnableJpaAuditing(auditorAwareRef = "auditorProvider")
    @Bean
    public AuditorAware<UUID> auditorProvider() {
        return new CurrentUserAuditor();
    }
}