// src/main/java/com/hospital/crud/specification/EmployeeSpecification.java
package com.hospital.crud.specification;

import com.hospital.crud.dto.request.EmployeeSearchRequest;
import com.hospital.crud.entity.Employee;
import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class EmployeeSpecification {

    private EmployeeSpecification() {}

    public static Specification<Employee> from(EmployeeSearchRequest req) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (hasText(req.name())) {
                String pattern = "%" + req.name().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("firstName")), pattern),
                        cb.like(cb.lower(root.get("lastName")),  pattern)
                ));
            }
            if (hasText(req.department())) {
                predicates.add(cb.equal(
                        cb.lower(root.get("department")),
                        req.department().toLowerCase()
                ));
            }
            if (hasText(req.designation())) {
                predicates.add(cb.equal(
                        cb.lower(root.get("designation")),
                        req.designation().toLowerCase()
                ));
            }
            if (hasText(req.email())) {
                predicates.add(cb.like(
                        cb.lower(root.get("email")),
                        "%" + req.email().toLowerCase() + "%"
                ));
            }
            if (req.status() != null) {
                predicates.add(cb.equal(root.get("status"), req.status()));
            }

            predicates.add(cb.equal(root.get("deleted"), false));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Employee> byStatus(EmployeeStatus status) {
        return (root, query, cb) -> cb.and(
                cb.equal(root.get("status"),  status),
                cb.equal(root.get("deleted"), false)
        );
    }

    public static Specification<Employee> notDeleted() {
        return (root, query, cb) -> cb.equal(root.get("deleted"), false);
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}