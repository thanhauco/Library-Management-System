package com.library.service;

import com.library.entity.SystemConfig;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service interface for system configuration management.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface SystemConfigService {

    /**
     * Gets all configurations.
     */
    List<SystemConfig> getAllConfigs();

    /**
     * Gets configurations by category.
     */
    List<SystemConfig> getConfigsByCategory(String category);

    /**
     * Gets all categories.
     */
    List<String> getAllCategories();

    /**
     * Gets a configuration by key.
     */
    Optional<SystemConfig> getConfigByKey(String key);

    /**
     * Gets a string value by key.
     */
    String getString(String key, String defaultValue);

    /**
     * Gets an integer value by key.
     */
    Integer getInteger(String key, Integer defaultValue);

    /**
     * Gets a long value by key.
     */
    Long getLong(String key, Long defaultValue);

    /**
     * Gets a decimal value by key.
     */
    BigDecimal getDecimal(String key, BigDecimal defaultValue);

    /**
     * Gets a boolean value by key.
     */
    Boolean getBoolean(String key, Boolean defaultValue);

    /**
     * Sets a configuration value.
     */
    SystemConfig setConfig(String key, String value);

    /**
     * Updates a configuration.
     */
    SystemConfig updateConfig(Long id, String value, String description);

    /**
     * Creates a new configuration.
     */
    SystemConfig createConfig(String key, String value, SystemConfig.ValueType type, 
                              String category, String description);

    /**
     * Deletes a configuration.
     */
    void deleteConfig(Long id);

    /**
     * Gets all configurations as a map.
     */
    Map<String, String> getAllConfigsAsMap();

    /**
     * Checks if maintenance mode is enabled.
     */
    boolean isMaintenanceMode();

    /**
     * Sets maintenance mode.
     */
    void setMaintenanceMode(boolean enabled);

    // ===========================
    // Library-specific Config Helpers
    // ===========================

    int getLoanPeriodDays();

    int getMaxRenewals();

    BigDecimal getFinePerDay();

    int getMaxActiveLoans();

    int getReservationExpiryDays();

    int getPickupDeadlineDays();

    BigDecimal getFineBlockThreshold();

    boolean isEmailNotificationsEnabled();

    int getDueReminderDays();
}
