package com.library.entity;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Reservation entity representing a book reservation request.
 * 
 * Allows users to reserve books that are currently unavailable.
 * When the book becomes available, the user is notified.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "reservations", indexes = {
        @Index(name = "idx_reservation_user", columnList = "user_id"),
        @Index(name = "idx_reservation_book", columnList = "book_id"),
        @Index(name = "idx_reservation_status", columnList = "status"),
        @Index(name = "idx_reservation_expiry", columnList = "expiry_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation extends BaseEntity {

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull(message = "Book is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @NotNull(message = "Reservation date is required")
    @Column(name = "reservation_date", nullable = false)
    private LocalDateTime reservationDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "notified_date")
    private LocalDateTime notifiedDate;

    @Column(name = "pickup_deadline")
    private LocalDate pickupDeadline;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ReservationStatus status = ReservationStatus.PENDING;

    @Column(name = "queue_position")
    private Integer queuePosition;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "notification_sent")
    @Builder.Default
    private Boolean notificationSent = false;

    @Column(name = "reminder_sent")
    @Builder.Default
    private Boolean reminderSent = false;

    /**
     * Reservation status enumeration.
     */
    public enum ReservationStatus {
        PENDING("Pending - Book Not Available"),
        READY("Ready for Pickup"),
        FULFILLED("Fulfilled - Book Borrowed"),
        EXPIRED("Expired"),
        CANCELLED("Cancelled by User"),
        CANCELLED_BY_STAFF("Cancelled by Staff");

        private final String displayName;

        ReservationStatus(String displayName) {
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
     * Checks if the reservation is still active.
     */
    public boolean isActive() {
        return status == ReservationStatus.PENDING || status == ReservationStatus.READY;
    }

    /**
     * Checks if the reservation has expired.
     */
    public boolean isExpired() {
        if (status == ReservationStatus.EXPIRED) {
            return true;
        }
        if (expiryDate != null && expiryDate.isBefore(LocalDate.now())) {
            return true;
        }
        if (pickupDeadline != null && pickupDeadline.isBefore(LocalDate.now()) && status == ReservationStatus.READY) {
            return true;
        }
        return false;
    }

    /**
     * Marks the reservation as ready for pickup.
     * 
     * @param pickupDays number of days to pick up the book
     */
    public void markReady(int pickupDays) {
        this.status = ReservationStatus.READY;
        this.notifiedDate = LocalDateTime.now();
        this.pickupDeadline = LocalDate.now().plusDays(pickupDays);
        this.notificationSent = true;
    }

    /**
     * Marks the reservation as fulfilled (book was borrowed).
     */
    public void markFulfilled() {
        this.status = ReservationStatus.FULFILLED;
    }

    /**
     * Cancels the reservation.
     * 
     * @param byStaff true if cancelled by staff, false if by user
     */
    public void cancel(boolean byStaff) {
        this.status = byStaff ? ReservationStatus.CANCELLED_BY_STAFF : ReservationStatus.CANCELLED;
    }

    /**
     * Marks the reservation as expired.
     */
    public void markExpired() {
        this.status = ReservationStatus.EXPIRED;
    }

    /**
     * Gets the number of days until expiry.
     */
    public long getDaysUntilExpiry() {
        if (pickupDeadline != null && status == ReservationStatus.READY) {
            return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), pickupDeadline);
        }
        if (expiryDate != null) {
            return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
        }
        return -1;
    }

    /**
     * Checks if pickup deadline is approaching (within 1 day).
     */
    public boolean isPickupDeadlineSoon() {
        if (status != ReservationStatus.READY || pickupDeadline == null) {
            return false;
        }
        long daysUntil = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), pickupDeadline);
        return daysUntil >= 0 && daysUntil <= 1;
    }

    @PrePersist
    private void prePersist() {
        if (reservationDate == null) {
            reservationDate = LocalDateTime.now();
        }
    }

    @PreUpdate
    private void preUpdate() {
        // Auto-expire if past deadline
        if (isExpired() && status != ReservationStatus.EXPIRED && 
            status != ReservationStatus.FULFILLED && 
            status != ReservationStatus.CANCELLED &&
            status != ReservationStatus.CANCELLED_BY_STAFF) {
            status = ReservationStatus.EXPIRED;
        }
    }
}
