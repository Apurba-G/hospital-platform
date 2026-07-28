// src/main/java/com/hospital/crud/mapper/EmployeeMapper.java
package com.hospital.crud.mapper;

import com.hospital.crud.dto.request.CreateEmployeeRequest;
import com.hospital.crud.dto.request.UpdateEmployeeRequest;
import com.hospital.crud.dto.response.EmployeeResponse;
import com.hospital.crud.dto.response.EmployeeSummaryResponse;
import com.hospital.crud.entity.Employee;
import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public Employee toEntity(CreateEmployeeRequest request) {
        Employee e = new Employee();
        e.setEmployeeCode(request.employeeCode());
        e.setFirstName(request.firstName());
        e.setLastName(request.lastName());
        e.setEmail(request.email());
        e.setDepartment(request.department());
        e.setDesignation(request.designation());
        e.setStatus(EmployeeStatus.PENDING_ACCOUNT);
        return e;
    }

    public void applyUpdate(UpdateEmployeeRequest request, Employee employee) {
        if (request.firstName()   != null) employee.setFirstName(request.firstName());
        if (request.lastName()    != null) employee.setLastName(request.lastName());
        if (request.department()  != null) employee.setDepartment(request.department());
        if (request.designation() != null) employee.setDesignation(request.designation());
        if (request.email()       != null) employee.setEmail(request.email());
    }

    public EmployeeResponse toResponse(Employee e) {
        return EmployeeResponse.from(e);
    }

    public EmployeeSummaryResponse toSummary(Employee e) {
        return new EmployeeSummaryResponse(
                e.getId(),
                e.getEmployeeCode(),
                e.getFirstName() + " " + e.getLastName(),
                e.getDepartment(),
                e.getDesignation(),
                e.getStatus()
        );
    }
}