// src/test/java/com/hospital/crud/controller/EmployeeControllerTest.java
package com.hospital.crud.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.crud.dto.request.CreateEmployeeRequest;
import com.hospital.crud.dto.request.EmployeeStatusUpdateRequest;
import com.hospital.crud.dto.request.UpdateEmployeeRequest;
import com.hospital.crud.dto.response.EmployeeResponse;
import com.hospital.crud.enums.EmployeeStatus;
import com.hospital.crud.exception.ResourceNotFoundException;
import com.hospital.crud.security.JwtAuthenticationEntryPoint;
import com.hospital.crud.security.JwtTokenValidator;
import com.hospital.crud.service.EmployeeService;
import com.hospital.crud.service.RevocationCheckService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class EmployeeControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private EmployeeService employeeService;

    // Security Filter Mock Beans (Required for JwtAuthenticationFilter context wiring)
    @MockBean private JwtTokenValidator jwtTokenValidator;
    @MockBean private RevocationCheckService revocationCheckService;
    @MockBean private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    private final UUID employeeId = UUID.randomUUID();
    private final UUID callerId   = UUID.randomUUID();

    @Test
    @DisplayName("POST /api/v1/employees creates employee and returns 201 Created")
    void create_validRequest_returns201() throws Exception {
        CreateEmployeeRequest request = new CreateEmployeeRequest(
                "EMP-1001", "Jane", "Doe", "jane.doe@hospital.org", "Cardiology", "Senior Nurse"
        );

        EmployeeResponse response = new EmployeeResponse(
                employeeId, "EMP-1001", "Jane", "Doe", "jane.doe@hospital.org",
                "Cardiology", "Senior Nurse", EmployeeStatus.PENDING_ACCOUNT, null, 0, Instant.now(), Instant.now()
        );

        when(employeeService.create(any(CreateEmployeeRequest.class), any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/employees")
                        .with(jwt().jwt(j -> j.subject(callerId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.employeeCode").value("EMP-1001"))
                .andExpect(jsonPath("$.data.status").value("PENDING_ACCOUNT"));
    }

    @Test
    @DisplayName("GET /api/v1/employees/{id} returns 200 OK with employee data")
    void getById_existingId_returns200() throws Exception {
        EmployeeResponse response = new EmployeeResponse(
                employeeId, "EMP-1001", "Jane", "Doe", "jane.doe@hospital.org",
                "Cardiology", "Senior Nurse", EmployeeStatus.ACTIVE, callerId, 1, Instant.now(), Instant.now()
        );

        when(employeeService.findById(employeeId)).thenReturn(response);

        mockMvc.perform(get("/api/v1/employees/{id}", employeeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(employeeId.toString()))
                .andExpect(jsonPath("$.data.email").value("jane.doe@hospital.org"));
    }

    @Test
    @DisplayName("GET /api/v1/employees/{id} returns 404 when employee does not exist")
    void getById_unknownId_returns404() throws Exception {
        when(employeeService.findById(employeeId)).thenThrow(new ResourceNotFoundException("Employee not found"));

        mockMvc.perform(get("/api/v1/employees/{id}", employeeId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PATCH /api/v1/employees/{id} updates employee and returns 200 OK")
    void update_validRequest_returns200() throws Exception {
        UpdateEmployeeRequest request = new UpdateEmployeeRequest(
                "Janet", null, null, "Oncology", null, 0
        );

        EmployeeResponse response = new EmployeeResponse(
                employeeId, "EMP-1001", "Janet", "Doe", "jane.doe@hospital.org",
                "Oncology", "Senior Nurse", EmployeeStatus.ACTIVE, callerId, 1, Instant.now(), Instant.now()
        );

        when(employeeService.update(eq(employeeId), any(UpdateEmployeeRequest.class), any())).thenReturn(response);

        mockMvc.perform(patch("/api/v1/employees/{id}", employeeId)
                        .with(jwt().jwt(j -> j.subject(callerId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Janet"))
                .andExpect(jsonPath("$.data.department").value("Oncology"));
    }

    @Test
    @DisplayName("PATCH /api/v1/employees/{id}/status changes status and returns 200 OK")
    void changeStatus_validRequest_returns200() throws Exception {
        EmployeeStatusUpdateRequest request = new EmployeeStatusUpdateRequest(EmployeeStatus.ACTIVE, "Activated", 0);

        EmployeeResponse response = new EmployeeResponse(
                employeeId, "EMP-1001", "Jane", "Doe", "jane.doe@hospital.org",
                "Cardiology", "Senior Nurse", EmployeeStatus.ACTIVE, callerId, 1, Instant.now(), Instant.now()
        );

        when(employeeService.changeStatus(eq(employeeId), any(EmployeeStatusUpdateRequest.class), any())).thenReturn(response);

        mockMvc.perform(patch("/api/v1/employees/{id}/status", employeeId)
                        .with(jwt().jwt(j -> j.subject(callerId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("DELETE /api/v1/employees/{id} returns 204 No Content")
    void delete_existingId_returns204() throws Exception {
        doNothing().when(employeeService).delete(employeeId);

        mockMvc.perform(delete("/api/v1/employees/{id}", employeeId))
                .andExpect(status().isNoContent());
    }
}