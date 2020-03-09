package com.library.entity;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Fine entity representing monetary penalties for overdue books.
 * 
 * Tracks fines, payments, and waivers for library members.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "fines", indexes = {
        @Index(name = "idx_fine_user", columnList = "user_id"),
        @Index(name = "idx_fine_loan", columnList = "loan_id"),
        @Index(name = "idx_fine_status", columnList = "status"),
        @Index(name = "idx_fine_created", columnList = "created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fine extends BaseEntity {

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id")
    private Loan loan;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Fine amount must be at least 0.01")
    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "amount_paid", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal amountPaid = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "fine_type", nullable = false, length = 30)
    @Builder.Default
    private FineType fineType = FineType.OVERDUE;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private FineStatus status = FineStatus.PENDING;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "paid_date")
    private LocalDateTime paidDate;

    @Size(max = 50, message = "Payment method cannot exceed 50 characters")
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Size(max = 100, message = "Transaction reference cannot exceed 100 characters")
    @Column(name = "transaction_reference", length = 100)
    private String transactionReference;

    @Column(name = "waived_amount", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal waivedAmount = BigDecimal.ZERO;

    @Size(max = 500, message = "Waiver reason cannot exceed 500 characters")
    @Column(name = "waiver_reason", length = 500)
    private String waiverReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "waived_by_user_id")
    private User waivedBy;

    @Column(name = "waived_date")
    private LocalDateTime waivedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collected_by_user_id")
    private User collectedBy;

    /**
     * Fine type enumeration.
     */
    public enum FineType {
        OVERDUE("Overdue Book Fine"),
        LOST_BOOK("Lost Book Replacement"),
        DAMAGED_BOOK("Damaged Book Fine"),
        PROCESSING_FEE("Processing Fee"),
        RESERVATION_NO_SHOW("Reservation No-Show"),
        OTHER("Other");

        private final String displayName;

        FineType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Fine status enumeration.
     */
    public enum FineStatus {
        PENDING("Payment Pending"),
        PARTIALLY_PAID("Partially Paid"),
        PAID("Fully Paid"),
        WAIVED("Waived"),
        PARTIALLY_WAIVED("Partially Waived"),
        CANCELLED("Cancelled");

        private final String displayName;

        FineStatus(String displayName) {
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
     * Gets the outstanding balance.
     */
    public BigDecimal getOutstandingBalance() {
        BigDecimal totalPaid = amountPaid != null ? amountPaid : BigDecimal.ZERO;
        BigDecimal totalWaived = waivedAmount != null ? waivedAmount : BigDecimal.ZERO;
        return amount.subtract(totalPaid).subtract(totalWaived);
    }

    /**
     * Checks if the fine is fully paid.
     */
    public boolean isFullyPaid() {
        return getOutstandingBalance().compareTo(BigDecimal.ZERO) <= 0;
    }

    /**
     * Records a payment.
     * 
     * @param paymentAmount the amount paid
     * @param method the payment method
     * @param reference the transaction reference
     * @param collector the staff who collected the payment
     */
    public void recordPayment(BigDecimal paymentAmount, String method, String reference, User collector) {
        this.amountPaid = (amountPaid != null ? amountPaid : BigDecimal.ZERO).add(paymentAmount);
        this.paymentMethod = method;
        this.transactionReference = reference;
        this.collectedBy = collector;
        
        if (isFullyPaid()) {
            this.status = FineStatus.PAID;
            this.paidDate = LocalDateTime.now();
        } else if (amountPaid.compareTo(BigDecimal.ZERO) > 0) {
            this.status = FineStatus.PARTIALLY_PAID;
        }
    }

    /**
     * Waives part or all of the fine.
     * 
     * @param waiveAmount the amount to waive
     * @param reason the reason for waiver
     * @param waivedByUser the staff who authorized the waiver
     */
    public void waive(BigDecimal waiveAmount, String reason, User waivedByUser) {
        BigDecimal outstanding = getOutstandingBalance();
        if (waiveAmount.compareTo(outstanding) > 0) {
            waiveAmount = outstanding;
        }
        
        this.waivedAmount = (waivedAmount != null ? this.waivedAmount : BigDecimal.ZERO).add(waiveAmount);
        this.waiverReason = reason;
        this.waivedBy = waivedByUser;
        this.waivedDate = LocalDateTime.now();
        
        if (isFullyPaid()) {
            this.status = FineStatus.WAIVED;
        } else {
            this.status = FineStatus.PARTIALLY_WAIVED;
        }
    }

    /**
     * Waives the entire remaining balance.
     */
    public void waiveFully(String reason, User waivedByUser) {
        waive(getOutstandingBalance(), reason, waivedByUser);
    }

    /**
     * Cancels the fine.
     */
    public void cancel() {
        this.status = FineStatus.CANCELLED;
    }

    /**
     * Checks if the fine is overdue (past due date).
     */
    public boolean isOverdue() {
        return dueDate != null && 
               dueDate.isBefore(LocalDate.now()) && 
               status != FineStatus.PAID && 
               status != FineStatus.WAIVED &&
               status != FineStatus.CANCELLED;
    }

    /**
     * Creates a fine for an overdue loan.
     */
    public static Fine createOverdueFine(User user, Loan loan, BigDecimal amount) {
        return Fine.builder()
                .user(user)
                .loan(loan)
                .amount(amount)
                .fineType(FineType.OVERDUE)
                .status(FineStatus.PENDING)
                .description("Overdue fine for: " + loan.getBook().getTitle())
                .dueDate(LocalDate.now().plusDays(14))
                .build();
    }

    /**
     * Creates a fine for a lost book.
     */
    public static Fine createLostBookFine(User user, Loan loan, BigDecimal bookValue) {
        return Fine.builder()
                .user(user)
                .loan(loan)
                .amount(bookValue)
                .fineType(FineType.LOST_BOOK)
                .status(FineStatus.PENDING)
                .description("Lost book replacement: " + loan.getBook().getTitle())
                .dueDate(LocalDate.now().plusDays(30))
                .build();
    }
}
// Fix: Consider grace period
