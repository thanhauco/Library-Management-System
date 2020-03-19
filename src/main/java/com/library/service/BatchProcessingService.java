package com.library.service;

/**
 * Service interface for batch processing operations.
 * 
 * Handles scheduled and on-demand batch jobs.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface BatchProcessingService {

    /**
     * Marks all overdue loans.
     */
    int processOverdueLoans();

    /**
     * Processes expired reservations.
     */
    int processExpiredReservations();

    /**
     * Sends due date reminders.
     */
    int sendDueDateReminders();

    /**
     * Sends overdue notifications.
     */
    int sendOverdueNotifications();

    /**
     * Sends reservation ready notifications.
     */
    int sendReservationReadyNotifications();

    /**
     * Cleans up old audit logs.
     */
    int cleanupAuditLogs(int daysToKeep);

    /**
     * Calculates fines for overdue loans.
     */
    int calculateOverdueFines();

    /**
     * Full nightly batch processing.
     */
    BatchResult runNightlyBatch();

    /**
     * Batch processing result.
     */
    class BatchResult {
        private int overdueLoansMarked;
        private int expiredReservationsProcessed;
        private int dueReminderssSent;
        private int overdueNotificationsSent;
        private int reservationNotificationsSent;
        private int auditLogsCleanedUp;
        private int finesCalculated;

        // Getters and setters
        public int getOverdueLoansMarked() { return overdueLoansMarked; }
        public void setOverdueLoansMarked(int v) { this.overdueLoansMarked = v; }
        public int getExpiredReservationsProcessed() { return expiredReservationsProcessed; }
        public void setExpiredReservationsProcessed(int v) { this.expiredReservationsProcessed = v; }
        public int getDueReminderssSent() { return dueReminderssSent; }
        public void setDueReminderssSent(int v) { this.dueReminderssSent = v; }
        public int getOverdueNotificationsSent() { return overdueNotificationsSent; }
        public void setOverdueNotificationsSent(int v) { this.overdueNotificationsSent = v; }
        public int getReservationNotificationsSent() { return reservationNotificationsSent; }
        public void setReservationNotificationsSent(int v) { this.reservationNotificationsSent = v; }
        public int getAuditLogsCleanedUp() { return auditLogsCleanedUp; }
        public void setAuditLogsCleanedUp(int v) { this.auditLogsCleanedUp = v; }
        public int getFinesCalculated() { return finesCalculated; }
        public void setFinesCalculated(int v) { this.finesCalculated = v; }
    }
}
// Improvement: Add job status tracking
