package com.library.event;

import org.springframework.context.ApplicationEvent;

/**
 * Base event class for library domain events.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public abstract class LibraryEvent extends ApplicationEvent {

    private final String eventType;
    private final Long entityId;
    private final java.time.LocalDateTime timestamp;

    public LibraryEvent(Object source, String eventType, Long entityId) {
        super(source);
        this.eventType = eventType;
        this.entityId = entityId;
        this.timestamp = java.time.LocalDateTime.now();
    }

    public String getEventType() {
        return eventType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public java.time.LocalDateTime getTimestamp() {
        return timestamp;
    }

    // ===========================
    // Loan Events
    // ===========================

    public static class LoanCreatedEvent extends LibraryEvent {
        private final Long userId;
        private final Long bookId;

        public LoanCreatedEvent(Object source, Long loanId, Long userId, Long bookId) {
            super(source, "LOAN_CREATED", loanId);
            this.userId = userId;
            this.bookId = bookId;
        }

        public Long getUserId() { return userId; }
        public Long getBookId() { return bookId; }
    }

    public static class LoanReturnedEvent extends LibraryEvent {
        private final Long userId;
        private final boolean wasOverdue;

        public LoanReturnedEvent(Object source, Long loanId, Long userId, boolean wasOverdue) {
            super(source, "LOAN_RETURNED", loanId);
            this.userId = userId;
            this.wasOverdue = wasOverdue;
        }

        public Long getUserId() { return userId; }
        public boolean isWasOverdue() { return wasOverdue; }
    }

    public static class LoanOverdueEvent extends LibraryEvent {
        private final Long userId;
        private final int daysOverdue;

        public LoanOverdueEvent(Object source, Long loanId, Long userId, int daysOverdue) {
            super(source, "LOAN_OVERDUE", loanId);
            this.userId = userId;
            this.daysOverdue = daysOverdue;
        }

        public Long getUserId() { return userId; }
        public int getDaysOverdue() { return daysOverdue; }
    }

    // ===========================
    // Reservation Events
    // ===========================

    public static class ReservationCreatedEvent extends LibraryEvent {
        private final Long userId;
        private final Long bookId;
        private final int queuePosition;

        public ReservationCreatedEvent(Object source, Long reservationId, Long userId, Long bookId, int queuePosition) {
            super(source, "RESERVATION_CREATED", reservationId);
            this.userId = userId;
            this.bookId = bookId;
            this.queuePosition = queuePosition;
        }

        public Long getUserId() { return userId; }
        public Long getBookId() { return bookId; }
        public int getQueuePosition() { return queuePosition; }
    }

    public static class ReservationReadyEvent extends LibraryEvent {
        private final Long userId;
        private final java.time.LocalDate pickupDeadline;

        public ReservationReadyEvent(Object source, Long reservationId, Long userId, java.time.LocalDate pickupDeadline) {
            super(source, "RESERVATION_READY", reservationId);
            this.userId = userId;
            this.pickupDeadline = pickupDeadline;
        }

        public Long getUserId() { return userId; }
        public java.time.LocalDate getPickupDeadline() { return pickupDeadline; }
    }

    // ===========================
    // Fine Events
    // ===========================

    public static class FineCreatedEvent extends LibraryEvent {
        private final Long userId;
        private final java.math.BigDecimal amount;

        public FineCreatedEvent(Object source, Long fineId, Long userId, java.math.BigDecimal amount) {
            super(source, "FINE_CREATED", fineId);
            this.userId = userId;
            this.amount = amount;
        }

        public Long getUserId() { return userId; }
        public java.math.BigDecimal getAmount() { return amount; }
    }

    public static class FinePaidEvent extends LibraryEvent {
        private final Long userId;
        private final java.math.BigDecimal amountPaid;

        public FinePaidEvent(Object source, Long fineId, Long userId, java.math.BigDecimal amountPaid) {
            super(source, "FINE_PAID", fineId);
            this.userId = userId;
            this.amountPaid = amountPaid;
        }

        public Long getUserId() { return userId; }
        public java.math.BigDecimal getAmountPaid() { return amountPaid; }
    }

    // ===========================
    // User Events
    // ===========================

    public static class UserRegisteredEvent extends LibraryEvent {
        private final String email;

        public UserRegisteredEvent(Object source, Long userId, String email) {
            super(source, "USER_REGISTERED", userId);
            this.email = email;
        }

        public String getEmail() { return email; }
    }
}
