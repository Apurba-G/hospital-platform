// src/main/java/com/hospital/crud/bootstrap/EmployeeSeeder.java
package com.hospital.crud.bootstrap;

import com.hospital.crud.entity.Employee;
import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import com.hospital.crud.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@Profile("dev") // only runs in local dev — never in prod
public class EmployeeSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(EmployeeSeeder.class);
    private static final UUID SEEDER = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final EmployeeRepository employeeRepository;

    public EmployeeSeeder(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (employeeRepository.count() > 0) {
            log.info("[Seeder] Employees already exist — skipping seed");
            return;
        }

        List<Employee> seeds = List.of(
                buildEmployee("EMP-1001", "Jane",    "Doe",    "jane.doe@hospital.org",    "Cardiology",  "Senior Nurse",  EmployeeStatus.ACTIVE),
                buildEmployee("EMP-1002", "John",    "Smith",  "john.smith@hospital.org",  "Radiology",   "Doctor",        EmployeeStatus.ACTIVE),
                buildEmployee("EMP-1003", "Sarah",   "Connor", "s.connor@hospital.org",    "HR",          "HR Manager",    EmployeeStatus.ACTIVE),
                buildEmployee("EMP-1004", "Michael", "Lee",    "m.lee@hospital.org",       "Cardiology",  "Consultant",    EmployeeStatus.ON_LEAVE),
                buildEmployee("EMP-1005", "Emma",    "Brown",  "e.brown@hospital.org",     "Admin",       "Receptionist",  EmployeeStatus.PENDING_ACCOUNT)
        );

        employeeRepository.saveAll(seeds);
        log.info("[Seeder] Seeded {} employees", seeds.size());
    }

    private Employee buildEmployee(
            String code, String first, String last,
            String email, String dept, String designation, EmployeeStatus status
    ) {
        Employee e = new Employee();
        e.setEmployeeCode(code);
        e.setFirstName(first);
        e.setLastName(last);
        e.setEmail(email);
        e.setDepartment(dept);
        e.setDesignation(designation);
        e.setStatus(status);
        e.setCreatedBy(SEEDER);
        e.setUpdatedBy(SEEDER);
        return e;
    }
}