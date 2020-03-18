package com.library.service.impl;

import com.library.entity.SystemConfig;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.SystemConfigRepository;
import com.library.service.SystemConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementation of SystemConfigService for configuration management.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional
public class SystemConfigServiceImpl implements SystemConfigService {

    private static final Logger logger = LoggerFactory.getLogger(SystemConfigServiceImpl.class);

    private final SystemConfigRepository configRepository;

    public SystemConfigServiceImpl(SystemConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SystemConfig> getAllConfigs() {
        return configRepository.findAllActive();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SystemConfig> getConfigsByCategory(String category) {
        return configRepository.findByCategoryActive(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        return configRepository.findAllCategories();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SystemConfig> getConfigByKey(String key) {
        return configRepository.findByConfigKey(key);
    }

    @Override
    @Transactional(readOnly = true)
    public String getString(String key, String defaultValue) {
        return configRepository.findByConfigKey(key)
                .map(SystemConfig::getStringValue)
                .orElse(defaultValue);
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getInteger(String key, Integer defaultValue) {
        return configRepository.findByConfigKey(key)
                .map(SystemConfig::getIntValue)
                .orElse(defaultValue);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getLong(String key, Long defaultValue) {
        return configRepository.findByConfigKey(key)
                .map(SystemConfig::getLongValue)
                .orElse(defaultValue);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getDecimal(String key, BigDecimal defaultValue) {
        return configRepository.findByConfigKey(key)
                .map(SystemConfig::getDecimalValue)
                .orElse(defaultValue);
    }

    @Override
    @Transactional(readOnly = true)
    public Boolean getBoolean(String key, Boolean defaultValue) {
        return configRepository.findByConfigKey(key)
                .map(SystemConfig::getBooleanValue)
                .orElse(defaultValue);
    }

    @Override
    public SystemConfig setConfig(String key, String value) {
        SystemConfig config = configRepository.findByConfigKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Config", "key", key));
        
        config.setConfigValue(value);
        return configRepository.save(config);
    }

    @Override
    public SystemConfig updateConfig(Long id, String value, String description) {
        SystemConfig config = configRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Config", "id", id));
        
        config.setConfigValue(value);
        if (description != null) {
            config.setDescription(description);
        }
        return configRepository.save(config);
    }

    @Override
    public SystemConfig createConfig(String key, String value, SystemConfig.ValueType type,
                                      String category, String description) {
        if (configRepository.existsByConfigKey(key)) {
            throw new IllegalArgumentException("Config key already exists: " + key);
        }
        
        SystemConfig config = SystemConfig.builder()
                .configKey(key)
                .configValue(value)
                .valueType(type)
                .category(category)
                .description(description)
                .defaultValue(value)
                .isEditable(true)
                .build();
        
        return configRepository.save(config);
    }

    @Override
    public void deleteConfig(Long id) {
        SystemConfig config = configRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Config", "id", id));
        config.setIsActive(false);
        configRepository.save(config);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, String> getAllConfigsAsMap() {
        Map<String, String> map = new HashMap<>();
        configRepository.findAllActive().forEach(c -> map.put(c.getConfigKey(), c.getConfigValue()));
        return map;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isMaintenanceMode() {
        return getBoolean(SystemConfig.KEY_MAINTENANCE_MODE, false);
    }

    @Override
    public void setMaintenanceMode(boolean enabled) {
        setConfig(SystemConfig.KEY_MAINTENANCE_MODE, String.valueOf(enabled));
        logger.info("Maintenance mode set to: {}", enabled);
    }

    // ===========================
    // Library Config Helpers
    // ===========================

    @Override
    public int getLoanPeriodDays() {
        return getInteger(SystemConfig.KEY_LOAN_PERIOD_DAYS, 14);
    }

    @Override
    public int getMaxRenewals() {
        return getInteger(SystemConfig.KEY_MAX_RENEWALS, 2);
    }

    @Override
    public BigDecimal getFinePerDay() {
        return getDecimal(SystemConfig.KEY_FINE_PER_DAY, new BigDecimal("0.50"));
    }

    @Override
    public int getMaxActiveLoans() {
        return getInteger(SystemConfig.KEY_MAX_ACTIVE_LOANS, 5);
    }

    @Override
    public int getReservationExpiryDays() {
        return getInteger(SystemConfig.KEY_RESERVATION_EXPIRY_DAYS, 30);
    }

    @Override
    public int getPickupDeadlineDays() {
        return getInteger(SystemConfig.KEY_PICKUP_DEADLINE_DAYS, 3);
    }

    @Override
    public BigDecimal getFineBlockThreshold() {
        return getDecimal(SystemConfig.KEY_MAX_FINE_BLOCK_THRESHOLD, new BigDecimal("10.00"));
    }

    @Override
    public boolean isEmailNotificationsEnabled() {
        return getBoolean(SystemConfig.KEY_EMAIL_NOTIFICATIONS_ENABLED, true);
    }

    @Override
    public int getDueReminderDays() {
        return getInteger(SystemConfig.KEY_DUE_REMINDER_DAYS, 3);
    }
}
// Improvement: Dynamic config reload
