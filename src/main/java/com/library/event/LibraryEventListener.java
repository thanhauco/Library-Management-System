package com.library.event;

import com.library.service.AuditService;
import com.library.service.NotificationService;
import com.library.entity.AuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Event listener for handling library domain events.
 * 
 * Processes events asynchronously for notifications and audit logging.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Component
public class LibraryEventListener {

    private static final Logger logger = LoggerFactory.getLogger(LibraryEventListener.class);

    private final NotificationService notificationService;
    private final AuditService auditService;

    public LibraryEventListener(NotificationService notificationService, AuditService auditService) {
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    // ===========================
    // Loan Events
    // ===========================

    @EventListener
    @Async
    public void handleLoanCreated(LibraryEvent.LoanCreatedEvent event) {
        logger.info("Handling LoanCreatedEvent: loanId={}", event.getEntityId());
        
        auditService.logForEntity(
                AuditLog.AuditAction.BOOK_BORROWED,
                event.getUserId(),
                null,
                "Loan",
                event.getEntityId(),
                "Book borrowed: bookId=" + event.getBookId()
        );
    }

    @EventListener
    @Async
    public void handleLoanReturned(LibraryEvent.LoanReturnedEvent event) {
        logger.info("Handling LoanReturnedEvent: loanId={}", event.getEntityId());
        
        auditService.logForEntity(
                AuditLog.AuditAction.BOOK_RETURNED,
                event.getUserId(),
                null,
                "Loan",
                event.getEntityId(),
                "Book returned" + (event.isWasOverdue() ? " (was overdue)" : "")
        );
    }

    @EventListener
    @Async
    public void handleLoanOverdue(LibraryEvent.LoanOverdueEvent event) {
        logger.info("Handling LoanOverdueEvent: loanId={}, daysOverdue={}", 
                event.getEntityId(), event.getDaysOverdue());
        
        // Send overdue notification
        notificationService.sendOverdueNotification(
                event.getUserId(),
                event.getEntityId(),
                event.getDaysOverdue()
        );
        
        // Log audit
        auditService.logForEntity(
                AuditLog.AuditAction.LOAN_OVERDUE,
                event.getUserId(),
                null,
                "Loan",
                event.getEntityId(),
                "Loan overdue: " + event.getDaysOverdue() + " days"
        );
    }

    // ===========================
    // Reservation Events
    // ===========================

    @EventListener
    @Async
    public void handleReservationCreated(LibraryEvent.ReservationCreatedEvent event) {
        logger.info("Handling ReservationCreatedEvent: reservationId={}", event.getEntityId());
        
        auditService.logForEntity(
                AuditLog.AuditAction.RESERVATION_CREATED,
                event.getUserId(),
                null,
                "Reservation",
                event.getEntityId(),
                "Reservation created: bookId=" + event.getBookId() + ", position=" + event.getQueuePosition()
        );
    }

    @EventListener
    @Async
    public void handleReservationReady(LibraryEvent.ReservationReadyEvent event) {
        logger.info("Handling ReservationReadyEvent: reservationId={}", event.getEntityId());
        
        // Send ready notification
        notificationService.sendReservationReadyNotification(
                event.getUserId(),
                event.getEntityId(),
                event.getPickupDeadline()
        );
    }

    // ===========================
    // Fine Events
    // ===========================

    @EventListener
    @Async
    public void handleFineCreated(LibraryEvent.FineCreatedEvent event) {
        logger.info("Handling FineCreatedEvent: fineId={}", event.getEntityId());
        
        // Send fine notification
        notificationService.sendFineNotification(
                event.getUserId(),
                event.getEntityId(),
                event.getAmount()
        );
        
        // Log audit
        auditService.logForEntity(
                AuditLog.AuditAction.FINE_CREATED,
                event.getUserId(),
                null,
                "Fine",
                event.getEntityId(),
                "Fine created: $" + event.getAmount()
        );
    }

    @EventListener
    @Async
    public void handleFinePaid(LibraryEvent.FinePaidEvent event) {
        logger.info("Handling FinePaidEvent: fineId={}", event.getEntityId());
        
        auditService.logForEntity(
                AuditLog.AuditAction.FINE_PAID,
                event.getUserId(),
                null,
                "Fine",
                event.getEntityId(),
                "Fine payment: $" + event.getAmountPaid()
        );
    }

    // ===========================
    // User Events
    // ===========================

    @EventListener
    @Async
    public void handleUserRegistered(LibraryEvent.UserRegisteredEvent event) {
        logger.info("Handling UserRegisteredEvent: userId={}", event.getEntityId());
        
        // Send welcome email
        notificationService.sendWelcomeEmail(event.getEntityId());
        
        // Log audit
        auditService.logForEntity(
                AuditLog.AuditAction.USER_CREATED,
                event.getEntityId(),
                null,
                "User",
                event.getEntityId(),
                "User registered: " + event.getEmail()
        );
    }
}
