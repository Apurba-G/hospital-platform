// src/main/java/com/hospital/crud/domain/StatusTransitionValidator.java
package com.hospital.crud.domain;

import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import com.hospital.crud.exception.InvalidStatusTransitionException;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class StatusTransitionValidator {

    private static final Map<EmployeeStatus, Set<EmployeeStatus>> ALLOWED =
            new EnumMap<>(EmployeeStatus.class);

    static {
        ALLOWED.put(EmployeeStatus.PENDING_ACCOUNT,   EnumSet.of(
                EmployeeStatus.ACTIVE,
                EmployeeStatus.ONBOARDING_FAILED
        ));
        ALLOWED.put(EmployeeStatus.ACTIVE,            EnumSet.of(
                EmployeeStatus.INACTIVE,
                EmployeeStatus.ON_LEAVE,
                EmployeeStatus.TERMINATED
        ));
        ALLOWED.put(EmployeeStatus.INACTIVE,          EnumSet.of(
                EmployeeStatus.ACTIVE,
                EmployeeStatus.TERMINATED
        ));
        ALLOWED.put(EmployeeStatus.ON_LEAVE,          EnumSet.of(
                EmployeeStatus.ACTIVE,
                EmployeeStatus.INACTIVE,
                EmployeeStatus.TERMINATED
        ));
        ALLOWED.put(EmployeeStatus.ONBOARDING_FAILED, EnumSet.of(
                EmployeeStatus.PENDING_ACCOUNT
        ));
        ALLOWED.put(EmployeeStatus.TERMINATED,        EnumSet.noneOf(EmployeeStatus.class));
    }

    private StatusTransitionValidator() {}

    public static void validate(EmployeeStatus from, EmployeeStatus to) {
        if (from == to) {
            throw new InvalidStatusTransitionException(
                    "Employee is already in status " + from
            );
        }
        Set<EmployeeStatus> allowed = ALLOWED.getOrDefault(from, EnumSet.noneOf(EmployeeStatus.class));
        if (!allowed.contains(to)) {
            throw new InvalidStatusTransitionException(
                    "Transition from " + from + " to " + to + " is not permitted. " +
                            "Allowed targets: " + allowed
            );
        }
    }
}