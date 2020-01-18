package com.library.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Abstract base entity providing common fields for all JPA entities.
 * 
 * This class provides:
 * - Primary key generation using IDENTITY strategy
 * - Audit fields (created/modified timestamps and users)
 * - Version field for optimistic locking
 * - Proper equals/hashCode based on ID
 * 
 * All entity classes in the application should extend this base class
 * to ensure consistent auditing and identification behavior.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Primary key identifier.
     * Uses IDENTITY strategy for auto-increment across supported databases.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    /**
     * Timestamp when the entity was first persisted.
     * Automatically populated by JPA auditing.
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Identifier of the user who created this entity.
     * Automatically populated by JPA auditing.
     */
    @CreatedBy
    @Column(name = "created_by", nullable = false, updatable = false, length = 100)
    private String createdBy;

    /**
     * Timestamp when the entity was last modified.
     * Automatically updated by JPA auditing on each save.
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Identifier of the user who last modified this entity.
     * Automatically updated by JPA auditing on each save.
     */
    @LastModifiedBy
    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    /**
     * Version number for optimistic locking.
     * Prevents concurrent modification conflicts.
     */
    @Version
    @Column(name = "version")
    private Long version;

    /**
     * Soft delete flag to mark entities as inactive without physical deletion.
     */
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    /**
     * Pre-persist callback to set default values before initial save.
     */
    @PrePersist
    protected void onCreate() {
        if (isActive == null) {
            isActive = true;
        }
    }

    /**
     * Checks if this entity has been persisted (has an ID assigned).
     * 
     * @return true if the entity has an ID, false otherwise
     */
    public boolean isPersisted() {
        return id != null;
    }

    /**
     * Marks the entity as deleted (soft delete).
     */
    public void softDelete() {
        this.isActive = false;
    }

    /**
     * Restores a soft-deleted entity.
     */
    public void restore() {
        this.isActive = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity that = (BaseEntity) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d]", getClass().getSimpleName(), id);
    }
}
