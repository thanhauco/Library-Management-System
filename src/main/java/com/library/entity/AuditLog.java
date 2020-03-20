package com.library.entity;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * AuditLog entity for tracking system activities.
 * 
 * Records all significant actions performed in the system
 * for security, compliance, and debugging purposes.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_audit_user", columnList = "user_id"),
        @Index(name = "idx_audit_action", columnList = "action"),
        @Index(name = "idx_audit_entity", columnList = "entity_type, entity_id"),
        @Index(name = "idx_audit_timestamp", columnList = "timestamp")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Size(max = 100, message = "Username cannot exceed 100 characters")
    @Column(name = "username", length = 100)
    private String username;

    @NotNull(message = "Action is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 50)
    private AuditAction action;

    @Size(max = 100, message = "Entity type cannot exceed 100 characters")
    @Column(name = "entity_type", length = 100)
    private String entityType;

    @Column(name = "entity_id")
    private Long entityId;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    @Column(name = "description", length = 2000)
    private String description;

    @Size(max = 50, message = "IP address cannot exceed 50 characters")
    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Size(max = 500, message = "User agent cannot exceed 500 characters")
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    @NotNull(message = "Timestamp is required")
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    @Builder.Default
    private AuditStatus status = AuditStatus.SUCCESS;

    @Size(max = 500, message = "Error message cannot exceed 500 characters")
    @Column(name = "error_message", length = 500)
    private String errorMessage;

    /**
     * Audit action types.
     */
    public enum AuditAction {
        // Authentication
        LOGIN,
        LOGOUT,
        LOGIN_FAILED,
        PASSWORD_CHANGED,
        PASSWORD_RESET,
        
        // User Management
        USER_CREATED,
        USER_UPDATED,
        USER_DELETED,
        USER_ACTIVATED,
        USER_DEACTIVATED,
        ROLE_ASSIGNED,
        ROLE_REMOVED,
        
        // Book Management
        BOOK_CREATED,
        BOOK_UPDATED,
        BOOK_DELETED,
        
        // Loan Operations
        BOOK_BORROWED,
        BOOK_RETURNED,
        LOAN_RENEWED,
        LOAN_OVERDUE,
        
        // Reservation Operations
        RESERVATION_CREATED,
        RESERVATION_CANCELLED,
        RESERVATION_FULFILLED,
        
        // Fine Operations
        FINE_CREATED,
        FINE_PAID,
        FINE_WAIVED,
        
        // System Operations
        SYSTEM_CONFIG_CHANGED,
        REPORT_GENERATED,
        DATA_EXPORTED,
        DATA_IMPORTED,
        BATCH_PROCESS_RUN
    }

    /**
     * Audit status.
     */
    public enum AuditStatus {
        SUCCESS,
        FAILURE,
        WARNING
    }

    @PrePersist
    private void prePersist() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }

    /**
     * Builder helper for creating audit log entries.
     */
    public static AuditLog create(AuditAction action, Long userId, String username) {
        return AuditLog.builder()
                .action(action)
                .userId(userId)
                .username(username)
                .timestamp(LocalDateTime.now())
                .status(AuditStatus.SUCCESS)
                .build();
    }

    /**
     * Sets entity information.
     */
    public AuditLog forEntity(String entityType, Long entityId) {
        this.entityType = entityType;
        this.entityId = entityId;
        return this;
    }

    /**
     * Sets description.
     */
    public AuditLog withDescription(String description) {
        this.description = description;
        return this;
    }

    /**
     * Sets request info.
     */
    public AuditLog fromRequest(String ipAddress, String userAgent) {
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        return this;
    }

    /**
     * Records changed values.
     */
    public AuditLog withChanges(String oldValue, String newValue) {
        this.oldValue = oldValue;
        this.newValue = newValue;
        return this;
    }

    /**
     * Marks as failed.
     */
    public AuditLog failed(String errorMessage) {
        this.status = AuditStatus.FAILURE;
        this.errorMessage = errorMessage;
        return this;
    }
}
