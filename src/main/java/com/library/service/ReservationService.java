package com.library.service;

import com.library.dto.ReservationCreateDTO;
import com.library.dto.ReservationDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Reservation management operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface ReservationService {

    // ===========================
    // Core Operations
    // ===========================

    ReservationDTO createReservation(ReservationCreateDTO createDTO);

    ReservationDTO cancelReservation(Long reservationId, boolean byStaff);

    Optional<ReservationDTO> getReservationById(Long id);

    Page<ReservationDTO> getAllReservations(Pageable pageable);

    // ===========================
    // User Operations
    // ===========================

    Page<ReservationDTO> getReservationsByUser(Long userId, Pageable pageable);

    List<ReservationDTO> getActiveReservationsForUser(Long userId);

    Page<ReservationDTO> getReservationHistoryForUser(Long userId, Pageable pageable);

    long countActiveReservationsForUser(Long userId);

    // ===========================
    // Book Operations
    // ===========================

    List<ReservationDTO> getActiveReservationsForBook(Long bookId);

    int getQueuePositionForBook(Long bookId);

    boolean hasUserReservedBook(Long userId, Long bookId);

    // ===========================
    // Ready for Pickup
    // ===========================

    Page<ReservationDTO> getReadyForPickup(Pageable pageable);

    ReservationDTO markReadyForPickup(Long reservationId);

    ReservationDTO fulfillReservation(Long reservationId);

    // ===========================
    // Queue Management
    // ===========================

    void processNextInQueue(Long bookId);

    void updateQueuePositions(Long bookId);

    // ===========================
    // Expiry Management
    // ===========================

    int processExpiredReservations();

    List<ReservationDTO> getExpiringReservations(int daysAhead);
}
