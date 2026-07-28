// src/test/java/com/hospital/crud/domain/StatusTransitionValidatorTest.java
package com.hospital.crud.domain;

import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import com.hospital.crud.exception.InvalidStatusTransitionException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.hospital.crud.enums.EmployeeStatus.*;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StatusTransitionValidatorTest {

    @ParameterizedTest(name = "{0} -> {1} is allowed")
    @MethodSource("legalTransitions")
    void allowsLegalTransitions(EmployeeStatus from, EmployeeStatus to) {
        assertThatCode(() -> StatusTransitionValidator.validate(from, to))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "{0} -> {1} is rejected")
    @MethodSource("illegalTransitions")
    void rejectsIllegalTransitions(EmployeeStatus from, EmployeeStatus to) {
        assertThatThrownBy(() -> StatusTransitionValidator.validate(from, to))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @ParameterizedTest(name = "{0} cannot transition to itself")
    @MethodSource("allStatuses")
    void rejectsSelfTransition(EmployeeStatus status) {
        assertThatThrownBy(() -> StatusTransitionValidator.validate(status, status))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageContaining("already in status");
    }

    static Stream<Arguments> legalTransitions() {
        return Stream.of(
                Arguments.of(PENDING_ACCOUNT,   ACTIVE),
                Arguments.of(PENDING_ACCOUNT,   ONBOARDING_FAILED),
                Arguments.of(ACTIVE,            INACTIVE),
                Arguments.of(ACTIVE,            ON_LEAVE),
                Arguments.of(ACTIVE,            TERMINATED),
                Arguments.of(INACTIVE,          ACTIVE),
                Arguments.of(INACTIVE,          TERMINATED),
                Arguments.of(ON_LEAVE,          ACTIVE),
                Arguments.of(ON_LEAVE,          INACTIVE),
                Arguments.of(ON_LEAVE,          TERMINATED),
                Arguments.of(ONBOARDING_FAILED, PENDING_ACCOUNT)
        );
    }

    static Stream<Arguments> illegalTransitions() {
        return Stream.of(
                Arguments.of(TERMINATED,        ACTIVE),
                Arguments.of(TERMINATED,        PENDING_ACCOUNT),
                Arguments.of(PENDING_ACCOUNT,   INACTIVE),
                Arguments.of(PENDING_ACCOUNT,   TERMINATED),
                Arguments.of(ONBOARDING_FAILED, ACTIVE),
                Arguments.of(INACTIVE,          ON_LEAVE)
        );
    }

    static Stream<EmployeeStatus> allStatuses() {
        return Stream.of(EmployeeStatus.values());
    }
}