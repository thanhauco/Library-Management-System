package com.library.entity;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.*;

/**
 * SystemConfig entity for storing application configuration.
 * 
 * Allows runtime configuration changes without redeployment.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "system_config", indexes = {
        @Index(name = "idx_config_key", columnList = "config_key", unique = true),
        @Index(name = "idx_config_category", columnList = "category")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemConfig extends BaseEntity {

    @NotBlank(message = "Config key is required")
    @Size(max = 100, message = "Config key cannot exceed 100 characters")
    @Column(name = "config_key", nullable = false, unique = true, length = 100)
    private String configKey;

    @Column(name = "config_value", columnDefinition = "TEXT")
    private String configValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "value_type", length = 20)
    @Builder.Default
    private ValueType valueType = ValueType.STRING;

    @Size(max = 100, message = "Category cannot exceed 100 characters")
    @Column(name = "category", length = 100)
    private String category;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "default_value", columnDefinition = "TEXT")
    private String defaultValue;

    @Column(name = "is_editable")
    @Builder.Default
    private Boolean isEditable = true;

    @Column(name = "is_encrypted")
    @Builder.Default
    private Boolean isEncrypted = false;

    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    /**
     * Value types for configuration.
     */
    public enum ValueType {
        STRING,
        INTEGER,
        DECIMAL,
        BOOLEAN,
        JSON,
        DATE,
        LIST
    }

    // ===========================
    // Value Converters
    // ===========================

    public String getStringValue() {
        return configValue;
    }

    public Integer getIntValue() {
        try {
            return configValue != null ? Integer.parseInt(configValue) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Long getLongValue() {
        try {
            return configValue != null ? Long.parseLong(configValue) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Double getDoubleValue() {
        try {
            return configValue != null ? Double.parseDouble(configValue) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Boolean getBooleanValue() {
        return configValue != null ? Boolean.parseBoolean(configValue) : null;
    }

    public java.math.BigDecimal getDecimalValue() {
        try {
            return configValue != null ? new java.math.BigDecimal(configValue) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ===========================
    // Common Config Keys
    // ===========================

    public static final String KEY_LOAN_PERIOD_DAYS = "loan.period.days";
    public static final String KEY_MAX_RENEWALS = "loan.max.renewals";
    public static final String KEY_FINE_PER_DAY = "fine.per.day.amount";
    public static final String KEY_MAX_ACTIVE_LOANS = "user.max.active.loans";
    public static final String KEY_RESERVATION_EXPIRY_DAYS = "reservation.expiry.days";
    public static final String KEY_PICKUP_DEADLINE_DAYS = "reservation.pickup.deadline.days";
    public static final String KEY_MAX_FINE_BLOCK_THRESHOLD = "fine.block.threshold";
    public static final String KEY_EMAIL_NOTIFICATIONS_ENABLED = "notification.email.enabled";
    public static final String KEY_DUE_REMINDER_DAYS = "notification.due.reminder.days";
    public static final String KEY_MAINTENANCE_MODE = "system.maintenance.mode";
}
