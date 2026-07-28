// src/test/java/com/hospital/crud/service/EmployeeServiceImplTest.java
package com.hospital.crud.service;

import com.hospital.crud.dto.request.CreateEmployeeRequest;
import com.hospital.crud.dto.request.EmployeeStatusUpdateRequest;
import com.hospital.crud.dto.request.UpdateEmployeeRequest;
import com.hospital.crud.dto.response.EmployeeResponse;
import com.hospital.crud.entity.Employee;
import com.hospital.crud.enums.EmployeeStatus;
import com.hospital.crud.entity.EmployeeStatusHistory;
import com.hospital.crud.event.EmployeeEventPublisher;
import com.hospital.crud.event.EmployeeOnboardedEvent;
import com.hospital.crud.event.EmployeeStatusChangedEvent;
import com.hospital.crud.exception.ConflictException;
import com.hospital.crud.exception.InvalidStatusTransitionException;
import com.hospital.crud.exception.ResourceNotFoundException;
import com.hospital.crud.repository.EmployeeDocumentRepository;
import com.hospital.crud.repository.EmployeeRepository;
import com.hospital.crud.repository.EmployeeStatusHistoryRepository;
import com.hospital.crud.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock private EmployeeRepository              employeeRepository;
    @Mock private EmployeeStatusHistoryRepository  historyRepository;
    @Mock private EmployeeDocumentRepository       documentRepository;
    @Mock private EmployeeEventPublisher           eventPublisher;

    private EmployeeServiceImpl employeeService;

    private final UUID callerId   = UUID.randomUUID();
    private final UUID employeeId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeServiceImpl(
                employeeRepository, historyRepository, documentRepository, eventPublisher
        );
    }

    // ── create() ─────────────────────────────────────────────────────────

    @Nested
    class Create {

        @Test
        void createsEmployeeAndPublishesOnboardedEvent() {
            CreateEmployeeRequest request = new CreateEmployeeRequest(
                    "EMP-2001", "Jane", "Doe", "jane.doe@hospital.org", "Cardiology", "Nurse"
            );

            when(employeeRepository.existsByEmail(request.email())).thenReturn(false);
            when(employeeRepository.existsByEmployeeCode(request.employeeCode())).thenReturn(false);
            when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> {
                Employee e = inv.getArgument(0);
                e.setId(employeeId);
                return e;
            });

            EmployeeResponse response = employeeService.create(request, callerId);

            assertThat(response.employeeCode()).isEqualTo("EMP-2001");
            assertThat(response.status()).isEqualTo(EmployeeStatus.PENDING_ACCOUNT);
            verify(eventPublisher, times(1)).publish(any(EmployeeOnboardedEvent.class));
        }

        @Test
        void rejectsDuplicateEmail() {
            CreateEmployeeRequest request = new CreateEmployeeRequest(
                    "EMP-2002", "John", "Smith", "existing@hospital.org", "Radiology", "Doctor"
            );
            when(employeeRepository.existsByEmail(request.email())).thenReturn(true);

            assertThatThrownBy(() -> employeeService.create(request, callerId))
                    .isInstanceOf(ConflictException.class)
                    .hasMessageContaining("email");

            verify(employeeRepository, never()).save(any(Employee.class));
            verifyNoInteractions(eventPublisher);
        }

        @Test
        void rejectsDuplicateEmployeeCode() {
            CreateEmployeeRequest request = new CreateEmployeeRequest(
                    "EMP-2001", "John", "Smith", "new@hospital.org", "Radiology", "Doctor"
            );
            when(employeeRepository.existsByEmail(request.email())).thenReturn(false);
            when(employeeRepository.existsByEmployeeCode(request.employeeCode())).thenReturn(true);

            assertThatThrownBy(() -> employeeService.create(request, callerId))
                    .isInstanceOf(ConflictException.class)
                    .hasMessageContaining("code");
        }
    }

    // ── update() — optimistic locking ───────────────────────────────────

    @Nested
    class Update {

        @Test
        void updatesWhenVersionMatches() {
            Employee existing = buildEmployee(employeeId, EmployeeStatus.ACTIVE, 3);
            when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(existing));
            when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

            UpdateEmployeeRequest request = new UpdateEmployeeRequest(
                    "Janet", null, null, "Oncology", null, 3
            );

            EmployeeResponse response = employeeService.update(employeeId, request, callerId);

            assertThat(response.firstName()).isEqualTo("Janet");
            assertThat(response.department()).isEqualTo("Oncology");
        }

        @Test
        void rejectsStaleVersion() {
            Employee existing = buildEmployee(employeeId, EmployeeStatus.ACTIVE, 5);
            when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(existing));

            UpdateEmployeeRequest request = new UpdateEmployeeRequest(
                    "Janet", null, null, null, null, 3
            );

            assertThatThrownBy(() -> employeeService.update(employeeId, request, callerId))
                    .isInstanceOf(ConflictException.class)
                    .hasMessageContaining("modified by another request");

            verify(employeeRepository, never()).save(any(Employee.class));
        }

        @Test
        void throwsNotFoundForUnknownEmployee() {
            when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

            UpdateEmployeeRequest request = new UpdateEmployeeRequest(
                    "Janet", null, null, null, null, 1
            );

            assertThatThrownBy(() -> employeeService.update(employeeId, request, callerId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    // ── changeStatus() — state machine enforcement ──────────────────────

    @Nested
    class ChangeStatus {

        @Test
        void allowsLegalTransition() {
            Employee existing = buildEmployee(employeeId, EmployeeStatus.PENDING_ACCOUNT, 0);
            when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(existing));
            when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

            EmployeeStatusUpdateRequest request =
                    new EmployeeStatusUpdateRequest(EmployeeStatus.ACTIVE, "manual activation", 0);

            EmployeeResponse response = employeeService.changeStatus(employeeId, request, callerId);

            assertThat(response.status()).isEqualTo(EmployeeStatus.ACTIVE);
            verify(historyRepository, times(1)).save(any(EmployeeStatusHistory.class));
            verify(eventPublisher, times(1)).publish(any(EmployeeStatusChangedEvent.class));
        }

        @Test
        void rejectsIllegalTransition() {
            Employee existing = buildEmployee(employeeId, EmployeeStatus.TERMINATED, 0);
            when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(existing));

            EmployeeStatusUpdateRequest request =
                    new EmployeeStatusUpdateRequest(EmployeeStatus.ACTIVE, "cannot reactivate", 0);

            assertThatThrownBy(() -> employeeService.changeStatus(employeeId, request, callerId))
                    .isInstanceOf(InvalidStatusTransitionException.class);

            verify(historyRepository, never()).save(any(EmployeeStatusHistory.class));
            verifyNoInteractions(eventPublisher);
        }

        @Test
        void rejectsSelfTransition() {
            Employee existing = buildEmployee(employeeId, EmployeeStatus.ACTIVE, 0);
            when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(existing));

            EmployeeStatusUpdateRequest request =
                    new EmployeeStatusUpdateRequest(EmployeeStatus.ACTIVE, "no-op", 0);

            assertThatThrownBy(() -> employeeService.changeStatus(employeeId, request, callerId))
                    .isInstanceOf(InvalidStatusTransitionException.class)
                    .hasMessageContaining("already in status");
        }
    }

    // ── delete() — verified-document guard ──────────────────────────────

    @Nested
    class Delete {

        @Test
        void deletesWhenNoVerifiedDocuments() {
            Employee existing = buildEmployee(employeeId, EmployeeStatus.INACTIVE, 0);
            when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(existing));
            when(documentRepository.existsByEmployeeIdAndVerifiedTrue(employeeId)).thenReturn(false);

            employeeService.delete(employeeId);

            verify(employeeRepository, times(1)).delete(existing);
        }

        @Test
        void blocksDeleteWhenVerifiedDocumentsExist() {
            Employee existing = buildEmployee(employeeId, EmployeeStatus.INACTIVE, 0);
            when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(existing));
            when(documentRepository.existsByEmployeeIdAndVerifiedTrue(employeeId)).thenReturn(true);

            assertThatThrownBy(() -> employeeService.delete(employeeId))
                    .isInstanceOf(ConflictException.class)
                    .hasMessageContaining("verified documents");

            verify(employeeRepository, never()).delete(any(Employee.class));
        }
    }

    // ── Test helpers ─────────────────────────────────────────────────────

    private Employee buildEmployee(UUID id, EmployeeStatus status, int version) {
        Employee e = new Employee();
        e.setId(id);
        e.setEmployeeCode("EMP-9000");
        e.setFirstName("Test");
        e.setLastName("User");
        e.setEmail("test.user@hospital.org");
        e.setDepartment("General");
        e.setDesignation("Staff");
        e.setStatus(status);
        e.setVersion(version);
        return e;
    }
}