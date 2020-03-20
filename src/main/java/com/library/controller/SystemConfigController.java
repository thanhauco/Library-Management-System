package com.library.controller;

import com.library.entity.SystemConfig;
import com.library.exception.ResourceNotFoundException;
import com.library.service.SystemConfigService;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for system configuration management.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/admin/config")
@Api(tags = "System Configuration")
@PreAuthorize("hasRole('ADMIN')")
public class SystemConfigController {

    private static final Logger logger = LoggerFactory.getLogger(SystemConfigController.class);

    private final SystemConfigService configService;

    public SystemConfigController(SystemConfigService configService) {
        this.configService = configService;
    }

    @GetMapping
    @ApiOperation(value = "Get all configurations")
    public ResponseEntity<List<SystemConfig>> getAllConfigs() {
        List<SystemConfig> configs = configService.getAllConfigs();
        return ResponseEntity.ok(configs);
    }

    @GetMapping("/categories")
    @ApiOperation(value = "Get all configuration categories")
    public ResponseEntity<List<String>> getAllCategories() {
        List<String> categories = configService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/category/{category}")
    @ApiOperation(value = "Get configurations by category")
    public ResponseEntity<List<SystemConfig>> getConfigsByCategory(@PathVariable String category) {
        List<SystemConfig> configs = configService.getConfigsByCategory(category);
        return ResponseEntity.ok(configs);
    }

    @GetMapping("/key/{key}")
    @ApiOperation(value = "Get configuration by key")
    public ResponseEntity<SystemConfig> getConfigByKey(@PathVariable String key) {
        return configService.getConfigByKey(key)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Config", "key", key));
    }

    @GetMapping("/value/{key}")
    @ApiOperation(value = "Get configuration value by key")
    public ResponseEntity<Map<String, String>> getConfigValue(@PathVariable String key) {
        String value = configService.getString(key, null);
        if (value == null) {
            throw new ResourceNotFoundException("Config", "key", key);
        }
        Map<String, String> response = new HashMap<>();
        response.put("key", key);
        response.put("value", value);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "Update configuration")
    public ResponseEntity<SystemConfig> updateConfig(
            @PathVariable Long id,
            @RequestParam String value,
            @RequestParam(required = false) String description) {
        logger.info("Updating config id={} with value={}", id, value);
        SystemConfig config = configService.updateConfig(id, value, description);
        return ResponseEntity.ok(config);
    }

    @PutMapping("/key/{key}")
    @ApiOperation(value = "Update configuration by key")
    public ResponseEntity<SystemConfig> updateConfigByKey(
            @PathVariable String key,
            @RequestParam String value) {
        logger.info("Updating config key={} with value={}", key, value);
        SystemConfig config = configService.setConfig(key, value);
        return ResponseEntity.ok(config);
    }

    @PostMapping
    @ApiOperation(value = "Create new configuration")
    public ResponseEntity<SystemConfig> createConfig(
            @RequestParam String key,
            @RequestParam String value,
            @RequestParam(defaultValue = "STRING") SystemConfig.ValueType type,
            @RequestParam String category,
            @RequestParam(required = false) String description) {
        logger.info("Creating config key={}", key);
        SystemConfig config = configService.createConfig(key, value, type, category, description);
        return new ResponseEntity<>(config, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "Delete configuration")
    public ResponseEntity<Void> deleteConfig(@PathVariable Long id) {
        logger.info("Deleting config id={}", id);
        configService.deleteConfig(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/map")
    @ApiOperation(value = "Get all configurations as map")
    public ResponseEntity<Map<String, String>> getAllConfigsAsMap() {
        Map<String, String> configs = configService.getAllConfigsAsMap();
        return ResponseEntity.ok(configs);
    }

    // ===========================
    // Library-specific Configs
    // ===========================

    @GetMapping("/library")
    @ApiOperation(value = "Get library-specific configuration values")
    public ResponseEntity<Map<String, Object>> getLibraryConfigs() {
        Map<String, Object> configs = new HashMap<>();
        configs.put("loanPeriodDays", configService.getLoanPeriodDays());
        configs.put("maxRenewals", configService.getMaxRenewals());
        configs.put("finePerDay", configService.getFinePerDay());
        configs.put("maxActiveLoans", configService.getMaxActiveLoans());
        configs.put("reservationExpiryDays", configService.getReservationExpiryDays());
        configs.put("pickupDeadlineDays", configService.getPickupDeadlineDays());
        configs.put("fineBlockThreshold", configService.getFineBlockThreshold());
        configs.put("emailNotificationsEnabled", configService.isEmailNotificationsEnabled());
        configs.put("dueReminderDays", configService.getDueReminderDays());
        return ResponseEntity.ok(configs);
    }
}
// Improvement: Add config validation
