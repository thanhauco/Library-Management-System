package com.library.service;

import com.library.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Service interface for audit logging operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface AuditService {

    /**
     * Logs an action.
     */
    AuditLog log(AuditLog.AuditAction action, Long userId, String username, String description);

    /**
     * Logs an action for an entity.
     */
    AuditLog logForEntity(AuditLog.AuditAction action, Long userId, String username, 
                          String entityType, Long entityId, String description);

    /**
     * Logs an action with value changes.
     */
    AuditLog logWithChanges(AuditLog.AuditAction action, Long userId, String username,
                            String entityType, Long entityId, String oldValue, String newValue);

    /**
     * Logs a failed action.
     */
    AuditLog logFailure(AuditLog.AuditAction action, Long userId, String username, 
                        String description, String errorMessage);

    /**
     * Retrieves audit logs by user.
     */
    Page<AuditLog> getLogsByUser(Long userId, Pageable pageable);

    /**
     * Retrieves audit logs by action.
     */
    Page<AuditLog> getLogsByAction(AuditLog.AuditAction action, Pageable pageable);

    /**
     * Retrieves audit logs for an entity.
     */
    List<AuditLog> getLogsForEntity(String entityType, Long entityId);

    /**
     * Retrieves audit logs by time range.
     */
    Page<AuditLog> getLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * Retrieves failed actions.
     */
    Page<AuditLog> getFailedActions(Pageable pageable);

    /**
     * Searches audit logs.
     */
    Page<AuditLog> searchLogs(String keyword, Pageable pageable);

    /**
     * Gets action counts for statistics.
     */
    Map<AuditLog.AuditAction, Long> getActionCountsSince(LocalDateTime since);

    /**
     * Gets login activity.
     */
    List<AuditLog> getLoginActivitySince(LocalDateTime since);

    /**
     * Cleans up old audit logs.
     */
    int cleanupOldLogs(int daysToKeep);
}
