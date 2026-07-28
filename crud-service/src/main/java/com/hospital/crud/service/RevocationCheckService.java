// src/main/java/com/hospital/crud/security/RevocationCheckService.java
package com.hospital.crud.service;

import java.util.UUID;

public interface RevocationCheckService {
    boolean isRevoked(UUID userId);
}