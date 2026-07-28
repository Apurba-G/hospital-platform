// src/main/java/com/hospital/crud/enums/SortDirection.java
package com.hospital.crud.enums;

import org.springframework.data.domain.Sort;

public enum SortDirection {
    ASC, DESC;

    public Sort.Direction toSpring() {
        return this == ASC ? Sort.Direction.ASC : Sort.Direction.DESC;
    }
}