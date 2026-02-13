package com.mx.core.infrastructure.persistence.jpa.entity;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

/**
 * Abstract base class for auditable entities.
 * Provides automatic tracking of creation and modification metadata.
 * 
 * Fields are automatically populated by Spring Data JPA Auditing:
 * - createdAt: timestamp when entity was created
 * - createdBy: user ID who created the entity
 * - updatedAt: timestamp of last update
 * - updatedBy: user ID who last updated the entity
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
public abstract class Auditable {

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private UUID createdBy;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    @LastModifiedBy
    @Column(name = "updated_by")
    private UUID updatedBy;

    /**
     * Soft delete timestamp.
     * If not null, the entity is considered deleted.
     */
    @Column(name = "deleted_at")
    private Instant deletedAt;

    /**
     * Mark this entity as soft deleted.
     * @param deletedBy User ID who performed the deletion
     */
    public void softDelete(UUID deletedBy) {
        this.deletedAt = Instant.now();
        this.updatedBy = deletedBy;
        this.updatedAt = Instant.now();
    }

    /**
     * Check if this entity is soft deleted.
     */
    public boolean isDeleted() {
        return this.deletedAt != null;
    }

    /**
     * Restore a soft deleted entity.
     */
    public void restore() {
        this.deletedAt = null;
    }
}
