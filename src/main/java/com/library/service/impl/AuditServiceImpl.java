package com.library.service.impl;

import com.library.entity.AuditLog;
import com.library.repository.AuditLogRepository;
import com.library.service.AuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementation of AuditService for audit logging.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional
public class AuditServiceImpl implements AuditService {

    private static final Logger logger = LoggerFactory.getLogger(AuditServiceImpl.class);

    private final AuditLogRepository auditLogRepository;

    public AuditServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public AuditLog log(AuditLog.AuditAction action, Long userId, String username, String description) {
        AuditLog log = AuditLog.create(action, userId, username)
                .withDescription(description);
        return auditLogRepository.save(log);
    }

    @Override
    public AuditLog logForEntity(AuditLog.AuditAction action, Long userId, String username,
                                  String entityType, Long entityId, String description) {
        AuditLog log = AuditLog.create(action, userId, username)
                .forEntity(entityType, entityId)
                .withDescription(description);
        return auditLogRepository.save(log);
    }

    @Override
    public AuditLog logWithChanges(AuditLog.AuditAction action, Long userId, String username,
                                    String entityType, Long entityId, String oldValue, String newValue) {
        AuditLog log = AuditLog.create(action, userId, username)
                .forEntity(entityType, entityId)
                .withChanges(oldValue, newValue);
        return auditLogRepository.save(log);
    }

    @Override
    public AuditLog logFailure(AuditLog.AuditAction action, Long userId, String username,
                                String description, String errorMessage) {
        AuditLog log = AuditLog.create(action, userId, username)
                .withDescription(description)
                .failed(errorMessage);
        return auditLogRepository.save(log);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> getLogsByUser(Long userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> getLogsByAction(AuditLog.AuditAction action, Pageable pageable) {
        return auditLogRepository.findByAction(action, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsForEntity(String entityType, Long entityId) {
        return auditLogRepository.findByEntity(entityType, entityId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> getLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        return auditLogRepository.findByTimeRange(startTime, endTime, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> getFailedActions(Pageable pageable) {
        return auditLogRepository.findFailedActions(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> searchLogs(String keyword, Pageable pageable) {
        return auditLogRepository.search(keyword, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<AuditLog.AuditAction, Long> getActionCountsSince(LocalDateTime since) {
        List<Object[]> results = auditLogRepository.getActionCountsSince(since);
        Map<AuditLog.AuditAction, Long> counts = new HashMap<>();
        for (Object[] row : results) {
            AuditLog.AuditAction action = (AuditLog.AuditAction) row[0];
            Long count = (Long) row[1];
            counts.put(action, count);
        }
        return counts;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getLoginActivitySince(LocalDateTime since) {
        return auditLogRepository.findLoginActivitySince(since);
    }

    @Override
    public int cleanupOldLogs(int daysToKeep) {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(daysToKeep);
        int deleted = auditLogRepository.deleteOlderThan(cutoff);
        logger.info("Cleaned up {} audit logs older than {} days", deleted, daysToKeep);
        return deleted;
    }
}
// Improvement: Detailed audit logs
