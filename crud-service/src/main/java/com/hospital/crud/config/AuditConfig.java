// src/main/java/com/hospital/crud/config/AuditConfig.java
package com.hospital.crud.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class AuditConfig {
    // Activates @CreatedBy, @LastModifiedBy, @CreatedDate, @LastModifiedDate
    // on any entity extending AuditEntity.
    // The auditorProvider bean must be declared in JpaConfig.
}