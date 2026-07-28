// src/main/java/com/hospital/crud/storage/NoOpStorageService.java
package com.hospital.crud.storage;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!prod") // Active for dev, test, and default profiles
public class NoOpStorageService implements StorageService {

    @Override
    public String generateDownloadUrl(String fileRef) {
        return "http://localhost:9000/crud-docs/" + fileRef;
    }

    @Override
    public void delete(String fileRef) {
        // No-op for non-prod environments
    }
}