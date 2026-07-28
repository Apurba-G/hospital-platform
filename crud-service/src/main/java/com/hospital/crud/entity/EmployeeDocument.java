// src/main/java/com/hospital/crud/entity/EmployeeDocument.java
package com.hospital.crud.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(
        name = "employee_documents",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_edoc_employee_document_type",
                columnNames = {"employee_id", "document_type"}
        )
)
public class EmployeeDocument {

    @Id
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false, updatable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Employee employee;

    @Column(name = "document_type", nullable = false, length = 80)
    private String documentType;

    @Column(name = "file_ref", nullable = false, length = 512)
    private String fileRef;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(nullable = false)
    private boolean verified = false;

    @Column(name = "uploaded_at", updatable = false, nullable = false)
    private Instant uploadedAt;

    @Column(name = "uploaded_by", updatable = false, nullable = false)
    private UUID uploadedBy;

    @PrePersist
    protected void onCreate() {
        this.uploadedAt = Instant.now();
    }

    public static EmployeeDocument of(
            Employee employee,
            String documentType,
            String fileRef,
            LocalDate expiryDate,
            UUID uploadedBy
    ) {
        EmployeeDocument doc = new EmployeeDocument();
        doc.employee     = employee;
        doc.documentType = documentType.toUpperCase(Locale.ROOT);
        doc.fileRef      = fileRef;
        doc.expiryDate   = expiryDate;
        doc.uploadedBy   = uploadedBy;
        return doc;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────

    public UUID getId()              { return id; }
    public Employee getEmployee()    { return employee; }
    public String getDocumentType()  { return documentType; }
    public String getFileRef()       { return fileRef; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public boolean isVerified()      { return verified; }
    public Instant getUploadedAt()   { return uploadedAt; }
    public UUID getUploadedBy()      { return uploadedBy; }

    public void setVerified(boolean verified)      { this.verified = verified; }
    public void setExpiryDate(LocalDate expiryDate){ this.expiryDate = expiryDate; }
    public void setFileRef(String fileRef)          { this.fileRef = fileRef; }
}