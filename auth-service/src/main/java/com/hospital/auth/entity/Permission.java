package com.hospital.auth.entity;

import com.hospital.auth.enums.PermissionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.UUID;

@Entity
@Table(name = "permissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
@ToString
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 64)
    private String name;

    @Column(name = "permission_type", nullable = false, length = 64)
    @Builder.Default
    private String permissionType = "STANDARD";

    public void setPermissionType(PermissionType type) {
        if (type != null) {
            this.permissionType = type.name();
        }
    }

    public void setPermissionType(String type) {
        this.permissionType = type;
    }

    public static class PermissionBuilder {
        private String permissionType = "STANDARD";

        public PermissionBuilder permissionType(PermissionType type) {
            if (type != null) {
                this.permissionType = type.name();
            }
            return this;
        }

        public PermissionBuilder permissionType(String type) {
            this.permissionType = type;
            return this;
        }
    }
}