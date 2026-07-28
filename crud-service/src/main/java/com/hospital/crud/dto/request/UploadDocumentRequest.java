// src/main/java/com/hospital/crud/dto/request/UploadDocumentRequest.java
package com.hospital.crud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UploadDocumentRequest(

        @NotBlank(message = "Document type is required")
        @Size(max = 80)
        String documentType,

        @NotBlank(message = "File reference is required")
        @Size(max = 512)
        String fileRef,

        LocalDate expiryDate
) {}