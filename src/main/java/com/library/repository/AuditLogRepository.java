package com.library.repository;

import com.library.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for AuditLog entity operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // ===========================
    // User-based Queries
    // ===========================

    Page<AuditLog> findByUserId(Long userId, Pageable pageable);

    Page<AuditLog> findByUsername(String username, Pageable pageable);

    @Query("SELECT a FROM AuditLog a WHERE a.userId = :userId AND a.timestamp >= :since ORDER BY a.timestamp DESC")
    List<AuditLog> findRecentByUser(@Param("userId") Long userId, @Param("since") LocalDateTime since);

    // ===========================
    // Action-based Queries
    // ===========================

    Page<AuditLog> findByAction(AuditLog.AuditAction action, Pageable pageable);

    @Query("SELECT a FROM AuditLog a WHERE a.action IN :actions ORDER BY a.timestamp DESC")
    Page<AuditLog> findByActionIn(@Param("actions") List<AuditLog.AuditAction> actions, Pageable pageable);

    // ===========================
    // Entity-based Queries
    // ===========================

    @Query("SELECT a FROM AuditLog a WHERE a.entityType = :entityType AND a.entityId = :entityId ORDER BY a.timestamp DESC")
    List<AuditLog> findByEntity(@Param("entityType") String entityType, @Param("entityId") Long entityId);

    Page<AuditLog> findByEntityType(String entityType, Pageable pageable);

    // ===========================
    // Time-based Queries
    // ===========================

    @Query("SELECT a FROM AuditLog a WHERE a.timestamp >= :startTime AND a.timestamp <= :endTime ORDER BY a.timestamp DESC")
    Page<AuditLog> findByTimeRange(@Param("startTime") LocalDateTime startTime, 
                                   @Param("endTime") LocalDateTime endTime, 
                                   Pageable pageable);

    @Query("SELECT a FROM AuditLog a WHERE a.timestamp >= :since ORDER BY a.timestamp DESC")
    Page<AuditLog> findSince(@Param("since") LocalDateTime since, Pageable pageable);

    // ===========================
    // Status-based Queries
    // ===========================

    Page<AuditLog> findByStatus(AuditLog.AuditStatus status, Pageable pageable);

    @Query("SELECT a FROM AuditLog a WHERE a.status = 'FAILURE' ORDER BY a.timestamp DESC")
    Page<AuditLog> findFailedActions(Pageable pageable);

    // ===========================
    // Security and Login Queries
    // ===========================

    @Query("SELECT a FROM AuditLog a WHERE a.action IN ('LOGIN', 'LOGOUT', 'LOGIN_FAILED') AND a.timestamp >= :since ORDER BY a.timestamp DESC")
    List<AuditLog> findLoginActivitySince(@Param("since") LocalDateTime since);

    @Query("SELECT a FROM AuditLog a WHERE a.action = 'LOGIN_FAILED' AND a.ipAddress = :ipAddress AND a.timestamp >= :since")
    List<AuditLog> findFailedLoginsFromIp(@Param("ipAddress") String ipAddress, @Param("since") LocalDateTime since);

    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.action = 'LOGIN_FAILED' AND a.username = :username AND a.timestamp >= :since")
    long countFailedLoginsByUser(@Param("username") String username, @Param("since") LocalDateTime since);

    // ===========================
    // Statistics Queries
    // ===========================

    @Query("SELECT a.action, COUNT(a) FROM AuditLog a WHERE a.timestamp >= :since GROUP BY a.action")
    List<Object[]> getActionCountsSince(@Param("since") LocalDateTime since);

    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.timestamp >= :since")
    long countSince(@Param("since") LocalDateTime since);

    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.action = :action AND a.timestamp >= :since")
    long countByActionSince(@Param("action") AuditLog.AuditAction action, @Param("since") LocalDateTime since);

    // ===========================
    // Cleanup Operations
    // ===========================

    @Modifying
    @Query("DELETE FROM AuditLog a WHERE a.timestamp < :before")
    int deleteOlderThan(@Param("before") LocalDateTime before);

    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.timestamp < :before")
    long countOlderThan(@Param("before") LocalDateTime before);

    // ===========================
    // Search
    // ===========================

    @Query("SELECT a FROM AuditLog a WHERE " +
           "(LOWER(a.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.entityType) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY a.timestamp DESC")
    Page<AuditLog> search(@Param("keyword") String keyword, Pageable pageable);
}
// Improvement: Add search to audit
