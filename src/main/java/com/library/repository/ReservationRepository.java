package com.library.repository;

import com.library.entity.Reservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Reservation entity operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // ===========================
    // Basic Finders
    // ===========================

    @Query("SELECT r FROM Reservation r LEFT JOIN FETCH r.user LEFT JOIN FETCH r.book WHERE r.id = :id")
    Optional<Reservation> findByIdWithDetails(@Param("id") Long id);

    Page<Reservation> findByStatus(Reservation.ReservationStatus status, Pageable pageable);

    List<Reservation> findByStatusIn(List<Reservation.ReservationStatus> statuses);

    // ===========================
    // User-based Queries
    // ===========================

    @Query("SELECT r FROM Reservation r WHERE r.user.id = :userId AND r.isActive = true")
    Page<Reservation> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT r FROM Reservation r WHERE r.user.id = :userId AND r.status IN ('PENDING', 'READY')")
    List<Reservation> findActiveReservationsForUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.user.id = :userId AND r.status IN ('PENDING', 'READY')")
    long countActiveReservationsByUser(@Param("userId") Long userId);

    @Query("SELECT r FROM Reservation r WHERE r.user.id = :userId ORDER BY r.reservationDate DESC")
    Page<Reservation> findReservationHistoryByUser(@Param("userId") Long userId, Pageable pageable);

    // ===========================
    // Book-based Queries
    // ===========================

    @Query("SELECT r FROM Reservation r WHERE r.book.id = :bookId AND r.status IN ('PENDING', 'READY') ORDER BY r.queuePosition ASC")
    List<Reservation> findActiveReservationsByBook(@Param("bookId") Long bookId);

    @Query("SELECT r FROM Reservation r WHERE r.book.id = :bookId AND r.status = 'PENDING' ORDER BY r.queuePosition ASC")
    List<Reservation> findPendingReservationsByBook(@Param("bookId") Long bookId);

    @Query("SELECT r FROM Reservation r WHERE r.book.id = :bookId AND r.user.id = :userId AND r.status IN ('PENDING', 'READY')")
    Optional<Reservation> findActiveReservationByUserAndBook(@Param("userId") Long userId, @Param("bookId") Long bookId);

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.book.id = :bookId AND r.status = 'PENDING'")
    int countPendingReservationsByBook(@Param("bookId") Long bookId);

    @Query("SELECT MAX(r.queuePosition) FROM Reservation r WHERE r.book.id = :bookId AND r.status = 'PENDING'")
    Integer getMaxQueuePositionForBook(@Param("bookId") Long bookId);

    // ===========================
    // Ready for Pickup Queries
    // ===========================

    @Query("SELECT r FROM Reservation r WHERE r.status = 'READY' AND r.pickupDeadline < :today")
    List<Reservation> findExpiredReadyReservations(@Param("today") LocalDate today);

    @Query("SELECT r FROM Reservation r WHERE r.status = 'READY' AND r.pickupDeadline = :date AND r.reminderSent = false")
    List<Reservation> findReservationsForPickupReminder(@Param("date") LocalDate date);

    @Query("SELECT r FROM Reservation r WHERE r.status = 'READY'")
    Page<Reservation> findReadyForPickup(Pageable pageable);

    // ===========================
    // Expiry Queries
    // ===========================

    @Query("SELECT r FROM Reservation r WHERE r.expiryDate < :today AND r.status = 'PENDING'")
    List<Reservation> findExpiredPendingReservations(@Param("today") LocalDate today);

    @Modifying
    @Query("UPDATE Reservation r SET r.status = 'EXPIRED' WHERE r.expiryDate < :today AND r.status = 'PENDING'")
    int markExpiredPendingReservations(@Param("today") LocalDate today);

    @Modifying
    @Query("UPDATE Reservation r SET r.status = 'EXPIRED' WHERE r.pickupDeadline < :today AND r.status = 'READY'")
    int markExpiredReadyReservations(@Param("today") LocalDate today);

    // ===========================
    // Statistics Queries
    // ===========================

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.status = :status")
    long countByStatus(@Param("status") Reservation.ReservationStatus status);

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.reservationDate >= :since")
    long countReservationsSince(@Param("since") java.time.LocalDateTime since);

    @Query("SELECT r.book.id, COUNT(r) as reservationCount FROM Reservation r WHERE r.status = 'PENDING' GROUP BY r.book.id ORDER BY reservationCount DESC")
    List<Object[]> findMostReservedBooks(Pageable pageable);

    // ===========================
    // Queue Management
    // ===========================

    @Modifying
    @Query("UPDATE Reservation r SET r.queuePosition = r.queuePosition - 1 WHERE r.book.id = :bookId AND r.queuePosition > :removedPosition AND r.status = 'PENDING'")
    int decrementQueuePositions(@Param("bookId") Long bookId, @Param("removedPosition") int removedPosition);

    @Query("SELECT r FROM Reservation r WHERE r.book.id = :bookId AND r.status = 'PENDING' AND r.queuePosition = 1")
    Optional<Reservation> findNextInQueue(@Param("bookId") Long bookId);

    // ===========================
    // Batch Operations
    // ===========================

    List<Reservation> findByIdIn(List<Long> ids);

    @Modifying
    @Query("UPDATE Reservation r SET r.notificationSent = true WHERE r.id IN :ids")
    int markNotificationSent(@Param("ids") List<Long> ids);

    @Modifying
    @Query("UPDATE Reservation r SET r.reminderSent = true WHERE r.id IN :ids")
    int markReminderSent(@Param("ids") List<Long> ids);
}
// Fix: Handle concurrent reservations
