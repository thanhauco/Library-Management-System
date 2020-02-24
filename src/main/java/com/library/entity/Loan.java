package com.library.entity;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Loan entity representing a book borrowing transaction.
 * 
 * Tracks book loans including borrow dates, due dates, returns,
 * renewals, and associated fines.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "loans", indexes = {
        @Index(name = "idx_loan_user", columnList = "user_id"),
        @Index(name = "idx_loan_book", columnList = "book_id"),
        @Index(name = "idx_loan_status", columnList = "status"),
        @Index(name = "idx_loan_due_date", columnList = "due_date"),
        @Index(name = "idx_loan_borrow_date", columnList = "borrow_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Loan extends BaseEntity {

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull(message = "Book is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @NotNull(message = "Borrow date is required")
    @Column(name = "borrow_date", nullable = false)
    private LocalDate borrowDate;

    @NotNull(message = "Due date is required")
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "return_date")
    private LocalDate returnDate;

    @Column(name = "original_due_date")
    private LocalDate originalDueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private LoanStatus status = LoanStatus.ACTIVE;

    @Column(name = "renewal_count")
    @Builder.Default
    private Integer renewalCount = 0;

    @Column(name = "max_renewals")
    @Builder.Default
    private Integer maxRenewals = 2;

    @Column(name = "fine_amount", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal fineAmount = BigDecimal.ZERO;

    @Column(name = "fine_paid")
    @Builder.Default
    private Boolean finePaid = false;

    @Column(name = "fine_paid_date")
    private LocalDateTime finePaidDate;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    @Column(name = "notes", length = 500)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issued_by_user_id")
    private User issuedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "returned_to_user_id")
    private User returnedTo;

    @Column(name = "notification_sent")
    @Builder.Default
    private Boolean notificationSent = false;

    @Column(name = "overdue_notification_sent")
    @Builder.Default
    private Boolean overdueNotificationSent = false;

    /**
     * Loan status enumeration.
     */
    public enum LoanStatus {
        ACTIVE("Currently Borrowed"),
        RETURNED("Returned"),
        OVERDUE("Overdue"),
        LOST("Reported Lost"),
        DAMAGED("Returned Damaged"),
        RENEWED("Renewed"),
        CANCELLED("Cancelled");

        private final String displayName;

        LoanStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // ===========================
    // Business Logic Methods
    // ===========================

    /**
     * Checks if the loan is currently overdue.
     */
    public boolean isOverdue() {
        if (status == LoanStatus.RETURNED || returnDate != null) {
            return false;
        }
        return dueDate.isBefore(LocalDate.now());
    }

    /**
     * Calculates the number of days overdue.
     */
    public long getOverdueDays() {
        if (!isOverdue()) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }

    /**
     * Checks if the loan can be renewed.
     */
    public boolean canRenew() {
        if (status != LoanStatus.ACTIVE && status != LoanStatus.RENEWED) {
            return false;
        }
        if (isOverdue()) {
            return false;
        }
        return renewalCount < maxRenewals;
    }

    /**
     * Renews the loan by extending the due date.
     * 
     * @param extensionDays number of days to extend
     * @return true if renewal was successful
     */
    public boolean renew(int extensionDays) {
        if (!canRenew()) {
            return false;
        }
        
        if (originalDueDate == null) {
            originalDueDate = dueDate;
        }
        
        dueDate = LocalDate.now().plusDays(extensionDays);
        renewalCount++;
        status = LoanStatus.RENEWED;
        return true;
    }

    /**
     * Marks the loan as returned.
     * 
     * @param returnedToUser the librarian who processed the return
     */
    public void markReturned(User returnedToUser) {
        this.returnDate = LocalDate.now();
        this.status = LoanStatus.RETURNED;
        this.returnedTo = returnedToUser;
        
        // Calculate final fine if overdue
        if (returnDate.isAfter(dueDate)) {
            calculateFine(BigDecimal.valueOf(0.50)); // Default fine per day
        }
    }

    /**
     * Calculates fine based on overdue days.
     * 
     * @param finePerDay fine amount per day
     */
    public void calculateFine(BigDecimal finePerDay) {
        long overdueDays;
        if (returnDate != null && returnDate.isAfter(dueDate)) {
            overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);
        } else if (isOverdue()) {
            overdueDays = getOverdueDays();
        } else {
            overdueDays = 0;
        }
        
        this.fineAmount = finePerDay.multiply(BigDecimal.valueOf(overdueDays));
    }

    /**
     * Marks the fine as paid.
     */
    public void markFinePaid() {
        this.finePaid = true;
        this.finePaidDate = LocalDateTime.now();
    }

    /**
     * Gets the remaining days until due.
     */
    public long getDaysUntilDue() {
        if (status == LoanStatus.RETURNED || returnDate != null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }

    /**
     * Checks if the loan is due soon (within 3 days).
     */
    public boolean isDueSoon() {
        long daysUntilDue = getDaysUntilDue();
        return daysUntilDue > 0 && daysUntilDue <= 3;
    }

    /**
     * Checks if fine is outstanding (unpaid).
     */
    public boolean hasFineOutstanding() {
        return fineAmount != null && 
               fineAmount.compareTo(BigDecimal.ZERO) > 0 && 
               !finePaid;
    }

    @PrePersist
    @PreUpdate
    private void updateStatus() {
        if (returnDate == null && isOverdue() && status == LoanStatus.ACTIVE) {
            status = LoanStatus.OVERDUE;
        }
    }
}
// Refactor: Simplify status checks
