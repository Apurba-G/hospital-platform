// src/main/java/com/hospital/crud/storage/StorageService.java
package com.hospital.crud.storage;

public interface StorageService {

    String generateDownloadUrl(String fileRef);

    void delete(String fileRef);
}