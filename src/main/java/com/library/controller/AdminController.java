package com.library.controller;

import com.library.dto.DashboardStatsDTO;
import com.library.dto.ReportDTO;
import com.library.entity.AuditLog;
import com.library.service.*;
import com.library.util.PageableUtils;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for admin dashboard and reports.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/admin")
@Api(tags = "Administration")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final StatisticsService statisticsService;
    private final ReportService reportService;
    private final AuditService auditService;
    private final SystemConfigService configService;
    private final LoanService loanService;
    private final ReservationService reservationService;

    public AdminController(StatisticsService statisticsService,
                          ReportService reportService,
                          AuditService auditService,
                          SystemConfigService configService,
                          LoanService loanService,
                          ReservationService reservationService) {
        this.statisticsService = statisticsService;
        this.reportService = reportService;
        this.auditService = auditService;
        this.configService = configService;
        this.loanService = loanService;
        this.reservationService = reservationService;
    }

    // ===========================
    // Dashboard
    // ===========================

    @GetMapping("/dashboard")
    @ApiOperation(value = "Get dashboard statistics")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
        logger.debug("REST request to get dashboard statistics");
        DashboardStatsDTO stats = statisticsService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/statistics/loans")
    @ApiOperation(value = "Get loan statistics")
    public ResponseEntity<Map<String, Object>> getLoanStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Map<String, Object> stats = statisticsService.getLoanStatistics(startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/statistics/fines")
    @ApiOperation(value = "Get fine statistics")
    public ResponseEntity<Map<String, Object>> getFineStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Map<String, Object> stats = statisticsService.getFineStatistics(startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/statistics/users")
    @ApiOperation(value = "Get user statistics")
    public ResponseEntity<Map<String, Object>> getUserStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Map<String, Object> stats = statisticsService.getUserStatistics(startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/statistics/inventory")
    @ApiOperation(value = "Get inventory statistics")
    public ResponseEntity<Map<String, Object>> getInventoryStatistics() {
        Map<String, Object> stats = statisticsService.getInventoryStatistics();
        return ResponseEntity.ok(stats);
    }

    // ===========================
    // Reports
    // ===========================

    @GetMapping("/reports/loans")
    @ApiOperation(value = "Generate loan report")
    public ResponseEntity<ReportDTO> generateLoanReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        ReportDTO report = reportService.generateLoanReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/reports/fines")
    @ApiOperation(value = "Generate fine report")
    public ResponseEntity<ReportDTO> generateFineReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        ReportDTO report = reportService.generateFineReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/reports/users")
    @ApiOperation(value = "Generate user activity report")
    public ResponseEntity<ReportDTO> generateUserActivityReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        ReportDTO report = reportService.generateUserActivityReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/reports/inventory")
    @ApiOperation(value = "Generate inventory report")
    public ResponseEntity<ReportDTO> generateInventoryReport() {
        ReportDTO report = reportService.generateInventoryReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/reports/overdue")
    @ApiOperation(value = "Generate overdue report")
    public ResponseEntity<ReportDTO> generateOverdueReport() {
        ReportDTO report = reportService.generateOverdueReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/reports/popular-books")
    @ApiOperation(value = "Generate popular books report")
    public ResponseEntity<ReportDTO> generatePopularBooksReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "20") int limit) {
        ReportDTO report = reportService.generatePopularBooksReport(startDate, endDate, limit);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/reports/export/{reportId}")
    @ApiOperation(value = "Export report")
    public ResponseEntity<byte[]> exportReport(
            @PathVariable String reportId,
            @RequestParam(defaultValue = "csv") String format) {
        // TODO: Implement actual report export
        byte[] data = new byte[0];
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report." + format)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    // ===========================
    // Audit Logs
    // ===========================

    @GetMapping("/audit-logs")
    @ApiOperation(value = "Get audit logs")
    public ResponseEntity<Page<AuditLog>> getAuditLogs(Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<AuditLog> logs = auditService.getLogsByTimeRange(
                LocalDateTime.now().minusDays(30),
                LocalDateTime.now(),
                validatedPageable
        );
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/audit-logs/user/{userId}")
    @ApiOperation(value = "Get audit logs by user")
    public ResponseEntity<Page<AuditLog>> getAuditLogsByUser(
            @PathVariable Long userId,
            Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<AuditLog> logs = auditService.getLogsByUser(userId, validatedPageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/audit-logs/action/{action}")
    @ApiOperation(value = "Get audit logs by action")
    public ResponseEntity<Page<AuditLog>> getAuditLogsByAction(
            @PathVariable AuditLog.AuditAction action,
            Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<AuditLog> logs = auditService.getLogsByAction(action, validatedPageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/audit-logs/search")
    @ApiOperation(value = "Search audit logs")
    public ResponseEntity<Page<AuditLog>> searchAuditLogs(
            @RequestParam String keyword,
            Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<AuditLog> logs = auditService.searchLogs(keyword, validatedPageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/audit-logs/failed")
    @ApiOperation(value = "Get failed actions")
    public ResponseEntity<Page<AuditLog>> getFailedActions(Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<AuditLog> logs = auditService.getFailedActions(validatedPageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/audit-logs/login-activity")
    @ApiOperation(value = "Get login activity")
    public ResponseEntity<List<AuditLog>> getLoginActivity() {
        List<AuditLog> logs = auditService.getLoginActivitySince(LocalDateTime.now().minusDays(7));
        return ResponseEntity.ok(logs);
    }

    @DeleteMapping("/audit-logs/cleanup")
    @ApiOperation(value = "Cleanup old audit logs")
    public ResponseEntity<Map<String, Object>> cleanupAuditLogs(
            @RequestParam(defaultValue = "90") int daysToKeep) {
        int deleted = auditService.cleanupOldLogs(daysToKeep);
        Map<String, Object> response = new HashMap<>();
        response.put("deletedCount", deleted);
        response.put("message", "Cleaned up logs older than " + daysToKeep + " days");
        return ResponseEntity.ok(response);
    }

    // ===========================
    // Batch Operations
    // ===========================

    @PostMapping("/batch/mark-overdue")
    @ApiOperation(value = "Mark all overdue loans")
    public ResponseEntity<Map<String, Object>> markOverdueLoans() {
        int count = loanService.markOverdueLoans();
        Map<String, Object> response = new HashMap<>();
        response.put("markedCount", count);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/batch/process-expired-reservations")
    @ApiOperation(value = "Process expired reservations")
    public ResponseEntity<Map<String, Object>> processExpiredReservations() {
        int count = reservationService.processExpiredReservations();
        Map<String, Object> response = new HashMap<>();
        response.put("processedCount", count);
        return ResponseEntity.ok(response);
    }

    // ===========================
    // System Status
    // ===========================

    @GetMapping("/system/status")
    @ApiOperation(value = "Get system status")
    public ResponseEntity<Map<String, Object>> getSystemStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("maintenanceMode", configService.isMaintenanceMode());
        status.put("serverTime", LocalDateTime.now());
        status.put("emailNotifications", configService.isEmailNotificationsEnabled());
        return ResponseEntity.ok(status);
    }

    @PostMapping("/system/maintenance")
    @ApiOperation(value = "Set maintenance mode")
    public ResponseEntity<Map<String, Object>> setMaintenanceMode(@RequestParam boolean enabled) {
        configService.setMaintenanceMode(enabled);
        Map<String, Object> response = new HashMap<>();
        response.put("maintenanceMode", enabled);
        response.put("message", enabled ? "Maintenance mode enabled" : "Maintenance mode disabled");
        return ResponseEntity.ok(response);
    }
}
// Improvement: Cache dashboard stats
