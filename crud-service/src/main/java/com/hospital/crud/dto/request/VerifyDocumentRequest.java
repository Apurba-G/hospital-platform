// src/main/java/com/hospital/crud/dto/request/VerifyDocumentRequest.java
package com.hospital.crud.dto.request;

import jakarta.validation.constraints.NotNull;

public record VerifyDocumentRequest(

        @NotNull(message = "Verified flag is required")
        Boolean verified
) {}