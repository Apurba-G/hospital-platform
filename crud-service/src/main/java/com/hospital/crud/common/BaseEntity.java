// src/main/java/com/hospital/crud/common/BaseEntity.java
package com.hospital.crud.common;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Version
    @Column(nullable = false)
    private int version;

    // Soft-delete flag — true = record is logically deleted, invisible to normal queries
    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    public UUID getId()                 { return id; }
    public void setId(UUID id)          { this.id = id; }
    public int getVersion()             { return version; }
    public void setVersion(int version) { this.version = version; }
    public boolean isDeleted()          { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
}