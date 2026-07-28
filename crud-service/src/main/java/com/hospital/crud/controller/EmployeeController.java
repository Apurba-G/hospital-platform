// src/main/java/com/hospital/crud/controller/EmployeeController.java
package com.hospital.crud.controller;

import com.hospital.crud.dto.request.CreateEmployeeRequest;
import com.hospital.crud.dto.request.EmployeeStatusUpdateRequest;
import com.hospital.crud.dto.request.UpdateEmployeeRequest;
import com.hospital.crud.dto.response.ApiResponse;
import com.hospital.crud.dto.response.EmployeeResponse;
import com.hospital.crud.dto.response.EmployeeStatusHistoryResponse;
import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import com.hospital.crud.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EmployeeResponse> create(
            @Valid @RequestBody CreateEmployeeRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ApiResponse.ok(employeeService.create(request, extractCallerId(jwt)));
    }

    @GetMapping("/{id}")
    public ApiResponse<EmployeeResponse> getById(@PathVariable UUID id) {
        return ApiResponse.ok(employeeService.findById(id));
    }

    @GetMapping("/by-code/{code}")
    public ApiResponse<EmployeeResponse> getByCode(@PathVariable String code) {
        return ApiResponse.ok(employeeService.findByEmployeeCode(code));
    }

    @GetMapping
    public ApiResponse<Page<EmployeeResponse>> list(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) EmployeeStatus status,
            @PageableDefault(size = 20, sort = "lastName") Pageable pageable
    ) {
        return ApiResponse.ok(employeeService.findAll(department, status, pageable));
    }

    @PatchMapping("/{id}")
    public ApiResponse<EmployeeResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEmployeeRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ApiResponse.ok(employeeService.update(id, request, extractCallerId(jwt)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        employeeService.delete(id);
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<EmployeeResponse> changeStatus(
            @PathVariable UUID id,
            @Valid @RequestBody EmployeeStatusUpdateRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ApiResponse.ok(employeeService.changeStatus(id, request, extractCallerId(jwt)));
    }

    @GetMapping("/{id}/status-history")
    public ApiResponse<Page<EmployeeStatusHistoryResponse>> getStatusHistory(
            @PathVariable UUID id,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok(employeeService.getStatusHistory(id, pageable));
    }

    private static final UUID SYSTEM_ACTOR_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private UUID extractCallerId(Jwt jwt) {
        if (jwt == null) {
            return SYSTEM_ACTOR_ID;
        }
        String sub = jwt.getSubject();
        if (sub != null) {
            try {
                return UUID.fromString(sub);
            } catch (IllegalArgumentException ignored) {
                // Fall back to claim if subject is username or email
            }
        }
        String userIdClaim = jwt.getClaimAsString("user_id");
        if (userIdClaim != null) {
            try {
                return UUID.fromString(userIdClaim);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return SYSTEM_ACTOR_ID;
    }
}