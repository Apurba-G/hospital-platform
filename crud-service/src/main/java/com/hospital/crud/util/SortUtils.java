// src/main/java/com/hospital/crud/util/SortUtils.java
package com.hospital.crud.util;

import org.springframework.data.domain.Sort;

import java.util.Set;

public final class SortUtils {

    private SortUtils() {}

    private static final Set<String> EMPLOYEE_SORT_FIELDS = Set.of(
            "lastName", "firstName", "employeeCode",
            "department", "designation", "status",
            "createdAt", "updatedAt"
    );

    public static Sort employeeSort(String field, String direction) {
        String safeField = EMPLOYEE_SORT_FIELDS.contains(field) ? field : "lastName";
        Sort.Direction dir = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return Sort.by(dir, safeField);
    }
}