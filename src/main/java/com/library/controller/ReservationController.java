package com.library.controller;

import com.library.dto.ReservationCreateDTO;
import com.library.dto.ReservationDTO;
import com.library.exception.ResourceNotFoundException;
import com.library.service.ReservationService;
import com.library.util.PageableUtils;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Reservation operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/reservations")
@Api(tags = "Reservations")
@Validated
public class ReservationController {

    private static final Logger logger = LoggerFactory.getLogger(ReservationController.class);

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Create a reservation", notes = "Reserves a book for a user")
    @ApiResponses({
            @ApiResponse(code = 201, message = "Reservation created successfully"),
            @ApiResponse(code = 400, message = "Invalid request or book already reserved by user")
    })
    public ResponseEntity<ReservationDTO> createReservation(@Valid @RequestBody ReservationCreateDTO createDTO) {
        logger.info("REST request to create reservation: user={}, book={}", 
                   createDTO.getUserId(), createDTO.getBookId());
        ReservationDTO reservation = reservationService.createReservation(createDTO);
        return new ResponseEntity<>(reservation, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Cancel a reservation")
    public ResponseEntity<ReservationDTO> cancelReservation(
            @ApiParam(value = "Reservation ID", required = true) @PathVariable Long id,
            @ApiParam(value = "Cancelled by staff") @RequestParam(defaultValue = "false") boolean byStaff) {
        logger.info("REST request to cancel reservation: id={}", id);
        ReservationDTO reservation = reservationService.cancelReservation(id, byStaff);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get reservation by ID")
    public ResponseEntity<ReservationDTO> getReservationById(
            @ApiParam(value = "Reservation ID", required = true) @PathVariable Long id) {
        return reservationService.getReservationById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get all reservations", notes = "Retrieves all reservations with pagination")
    public ResponseEntity<Page<ReservationDTO>> getAllReservations(Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<ReservationDTO> reservations = reservationService.getAllReservations(validatedPageable);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get reservations by user")
    public ResponseEntity<Page<ReservationDTO>> getReservationsByUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long userId,
            Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<ReservationDTO> reservations = reservationService.getReservationsByUser(userId, validatedPageable);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/user/{userId}/active")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get active reservations for user")
    public ResponseEntity<List<ReservationDTO>> getActiveReservationsForUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long userId) {
        List<ReservationDTO> reservations = reservationService.getActiveReservationsForUser(userId);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/book/{bookId}")
    @ApiOperation(value = "Get active reservations for book")
    public ResponseEntity<List<ReservationDTO>> getActiveReservationsForBook(
            @ApiParam(value = "Book ID", required = true) @PathVariable Long bookId) {
        List<ReservationDTO> reservations = reservationService.getActiveReservationsForBook(bookId);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/book/{bookId}/queue-position")
    @ApiOperation(value = "Get current queue position for book")
    public ResponseEntity<Map<String, Integer>> getQueuePosition(
            @ApiParam(value = "Book ID", required = true) @PathVariable Long bookId) {
        int position = reservationService.getQueuePositionForBook(bookId);
        Map<String, Integer> response = new HashMap<>();
        response.put("queuePosition", position);
        response.put("waitingCount", position);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/ready")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get reservations ready for pickup")
    public ResponseEntity<Page<ReservationDTO>> getReadyForPickup(Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<ReservationDTO> reservations = reservationService.getReadyForPickup(validatedPageable);
        return ResponseEntity.ok(reservations);
    }

    @PostMapping("/{id}/ready")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Mark reservation as ready for pickup")
    public ResponseEntity<ReservationDTO> markReadyForPickup(
            @ApiParam(value = "Reservation ID", required = true) @PathVariable Long id) {
        logger.info("REST request to mark reservation ready: id={}", id);
        ReservationDTO reservation = reservationService.markReadyForPickup(id);
        return ResponseEntity.ok(reservation);
    }

    @PostMapping("/{id}/fulfill")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Fulfill a reservation", notes = "Called when the reserved book is borrowed")
    public ResponseEntity<ReservationDTO> fulfillReservation(
            @ApiParam(value = "Reservation ID", required = true) @PathVariable Long id) {
        logger.info("REST request to fulfill reservation: id={}", id);
        ReservationDTO reservation = reservationService.fulfillReservation(id);
        return ResponseEntity.ok(reservation);
    }

    @PostMapping("/book/{bookId}/process-queue")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Process next in queue", notes = "Notifies next user in reservation queue")
    public ResponseEntity<Map<String, String>> processNextInQueue(
            @ApiParam(value = "Book ID", required = true) @PathVariable Long bookId) {
        reservationService.processNextInQueue(bookId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Queue processed successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/process-expired")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Process expired reservations")
    public ResponseEntity<Map<String, Object>> processExpiredReservations() {
        int count = reservationService.processExpiredReservations();
        Map<String, Object> response = new HashMap<>();
        response.put("expiredCount", count);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/expiring")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get expiring reservations")
    public ResponseEntity<List<ReservationDTO>> getExpiringReservations(
            @ApiParam(value = "Days ahead to check", defaultValue = "1") 
            @RequestParam(defaultValue = "1") int days) {
        List<ReservationDTO> reservations = reservationService.getExpiringReservations(days);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/user/{userId}/has-reserved/{bookId}")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Check if user has reserved a book")
    public ResponseEntity<Map<String, Boolean>> hasUserReservedBook(
            @PathVariable Long userId,
            @PathVariable Long bookId) {
        boolean hasReserved = reservationService.hasUserReservedBook(userId, bookId);
        Map<String, Boolean> response = new HashMap<>();
        response.put("hasReserved", hasReserved);
        return ResponseEntity.ok(response);
    }
}
