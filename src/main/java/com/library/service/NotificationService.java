package com.library.service;

/**
 * Service interface for notification operations.
 * 
 * Handles sending notifications via email, SMS, or push.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface NotificationService {

    /**
     * Sends an email notification.
     */
    void sendEmail(String to, String subject, String body);

    /**
     * Sends an email notification asynchronously.
     */
    void sendEmailAsync(String to, String subject, String body);

    /**
     * Sends a template-based email.
     */
    void sendTemplateEmail(String to, String templateName, java.util.Map<String, Object> variables);

    /**
     * Sends a due date reminder notification.
     */
    void sendDueDateReminder(Long userId, Long loanId, java.time.LocalDate dueDate);

    /**
     * Sends an overdue notification.
     */
    void sendOverdueNotification(Long userId, Long loanId, int daysOverdue);

    /**
     * Sends a reservation ready notification.
     */
    void sendReservationReadyNotification(Long userId, Long reservationId, java.time.LocalDate pickupDeadline);

    /**
     * Sends a fine notification.
     */
    void sendFineNotification(Long userId, Long fineId, java.math.BigDecimal amount);

    /**
     * Sends a welcome email to new users.
     */
    void sendWelcomeEmail(Long userId);

    /**
     * Sends a password reset email.
     */
    void sendPasswordResetEmail(String email, String resetToken);

    /**
     * Sends an email verification email.
     */
    void sendVerificationEmail(String email, String verificationToken);

    /**
     * Checks if email notifications are enabled.
     */
    boolean isEmailEnabled();
}
// Improvement: Add async sending
