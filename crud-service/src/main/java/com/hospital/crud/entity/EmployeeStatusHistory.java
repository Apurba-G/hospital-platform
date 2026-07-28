// src/main/java/com/hospital/crud/entity/EmployeeStatusHistory.java
package com.hospital.crud.entity;

import com.hospital.crud.enums.EmployeeStatus; // Aligned with enums package
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "employee_status_history")
public class EmployeeStatusHistory {

    @Id
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false, updatable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Employee employee;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", nullable = false, length = 30)
    private EmployeeStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 30)
    private EmployeeStatus toStatus;

    @Column(length = 255)
    private String reason;

    @Column(name = "changed_by", nullable = false, updatable = false)
    private UUID changedBy;

    @Column(name = "changed_at", updatable = false, nullable = false)
    private Instant changedAt;

    @PrePersist
    protected void onCreate() {
        this.changedAt = Instant.now();
    }

    public static EmployeeStatusHistory record(
            Employee employee,
            EmployeeStatus from,
            EmployeeStatus to,
            String reason,
            UUID changedBy
    ) {
        EmployeeStatusHistory h = new EmployeeStatusHistory();
        h.employee   = employee;
        h.fromStatus = from;
        h.toStatus   = to;
        h.reason     = reason;
        h.changedBy  = changedBy;
        return h;
    }

    // ── Getters ────────────────────────────────────────────────────────────

    public UUID getId()                  { return id; }
    public Employee getEmployee()        { return employee; }
    public EmployeeStatus getFromStatus(){ return fromStatus; }
    public EmployeeStatus getToStatus()  { return toStatus; }
    public String getReason()            { return reason; }
    public UUID getChangedBy()           { return changedBy; }
    public Instant getChangedAt()        { return changedAt; }
}