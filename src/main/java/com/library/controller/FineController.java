package com.library.controller;

import com.library.dto.FineDTO;
import com.library.dto.FinePaymentDTO;
import com.library.entity.Fine;
import com.library.exception.ResourceNotFoundException;
import com.library.service.FineService;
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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Fine operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/fines")
@Api(tags = "Fines")
@Validated
public class FineController {

    private static final Logger logger = LoggerFactory.getLogger(FineController.class);

    private final FineService fineService;

    public FineController(FineService fineService) {
        this.fineService = fineService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Create a fine", notes = "Creates a new fine for a user")
    public ResponseEntity<FineDTO> createFine(
            @ApiParam(value = "User ID", required = true) @RequestParam Long userId,
            @ApiParam(value = "Loan ID") @RequestParam(required = false) Long loanId,
            @ApiParam(value = "Fine amount", required = true) @RequestParam BigDecimal amount,
            @ApiParam(value = "Fine type", required = true) @RequestParam Fine.FineType type,
            @ApiParam(value = "Description") @RequestParam(required = false) String description) {
        logger.info("REST request to create fine: user={}, amount={}, type={}", userId, amount, type);
        FineDTO fine = fineService.createFine(userId, loanId, amount, type, description);
        return new ResponseEntity<>(fine, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get fine by ID")
    public ResponseEntity<FineDTO> getFineById(
            @ApiParam(value = "Fine ID", required = true) @PathVariable Long id) {
        return fineService.getFineById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Fine", "id", id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get all fines")
    public ResponseEntity<Page<FineDTO>> getAllFines(Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<FineDTO> fines = fineService.getAllFines(validatedPageable);
        return ResponseEntity.ok(fines);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get fines by status")
    public ResponseEntity<Page<FineDTO>> getFinesByStatus(
            @ApiParam(value = "Fine status", required = true) @PathVariable Fine.FineStatus status,
            Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<FineDTO> fines = fineService.getFinesByStatus(status, validatedPageable);
        return ResponseEntity.ok(fines);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get fines by user")
    public ResponseEntity<Page<FineDTO>> getFinesByUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long userId,
            Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<FineDTO> fines = fineService.getFinesByUser(userId, validatedPageable);
        return ResponseEntity.ok(fines);
    }

    @GetMapping("/user/{userId}/unpaid")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get unpaid fines for user")
    public ResponseEntity<List<FineDTO>> getUnpaidFinesForUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long userId) {
        List<FineDTO> fines = fineService.getUnpaidFinesForUser(userId);
        return ResponseEntity.ok(fines);
    }

    @GetMapping("/user/{userId}/total-outstanding")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get total outstanding fines for user")
    public ResponseEntity<Map<String, Object>> getTotalOutstandingForUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long userId) {
        BigDecimal total = fineService.getTotalOutstandingForUser(userId);
        boolean hasOutstanding = fineService.hasOutstandingFines(userId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("totalOutstanding", total);
        response.put("hasOutstandingFines", hasOutstanding);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/pay")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Record a payment", notes = "Records a payment for a fine")
    public ResponseEntity<FineDTO> recordPayment(@Valid @RequestBody FinePaymentDTO paymentDTO) {
        logger.info("REST request to record payment: fineId={}, amount={}", 
                   paymentDTO.getFineId(), paymentDTO.getAmount());
        FineDTO fine = fineService.recordPayment(paymentDTO);
        return ResponseEntity.ok(fine);
    }

    @PostMapping("/{id}/pay-full")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Pay fine in full")
    public ResponseEntity<FineDTO> payInFull(
            @ApiParam(value = "Fine ID", required = true) @PathVariable Long id,
            @ApiParam(value = "Payment method", required = true) @RequestParam String paymentMethod,
            @ApiParam(value = "Transaction reference") @RequestParam(required = false) String transactionReference) {
        logger.info("REST request to pay fine in full: fineId={}", id);
        FineDTO fine = fineService.recordFullPayment(id, paymentMethod, transactionReference);
        return ResponseEntity.ok(fine);
    }

    @PostMapping("/{id}/waive")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Waive a fine", notes = "Waives part or all of a fine")
    public ResponseEntity<FineDTO> waiveFine(
            @ApiParam(value = "Fine ID", required = true) @PathVariable Long id,
            @ApiParam(value = "Amount to waive", required = true) @RequestParam BigDecimal amount,
            @ApiParam(value = "Reason for waiver", required = true) @RequestParam String reason) {
        logger.info("REST request to waive fine: fineId={}, amount={}", id, amount);
        FineDTO fine = fineService.waiveFine(id, amount, reason);
        return ResponseEntity.ok(fine);
    }

    @PostMapping("/{id}/waive-full")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Waive fine completely")
    public ResponseEntity<FineDTO> waiveFullFine(
            @ApiParam(value = "Fine ID", required = true) @PathVariable Long id,
            @ApiParam(value = "Reason for waiver", required = true) @RequestParam String reason) {
        logger.info("REST request to waive fine completely: fineId={}", id);
        FineDTO fine = fineService.waiveFullFine(id, reason);
        return ResponseEntity.ok(fine);
    }

    @GetMapping("/loan/{loanId}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get fines by loan")
    public ResponseEntity<List<FineDTO>> getFinesByLoan(
            @ApiParam(value = "Loan ID", required = true) @PathVariable Long loanId) {
        List<FineDTO> fines = fineService.getFinesByLoan(loanId);
        return ResponseEntity.ok(fines);
    }

    @PostMapping("/loan/{loanId}/overdue")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Create overdue fine for loan")
    public ResponseEntity<FineDTO> createOverdueFine(
            @ApiParam(value = "Loan ID", required = true) @PathVariable Long loanId) {
        logger.info("REST request to create overdue fine: loanId={}", loanId);
        FineDTO fine = fineService.createOverdueFine(loanId);
        return new ResponseEntity<>(fine, HttpStatus.CREATED);
    }

    @PostMapping("/loan/{loanId}/lost")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Create lost book fine")
    public ResponseEntity<FineDTO> createLostBookFine(
            @ApiParam(value = "Loan ID", required = true) @PathVariable Long loanId,
            @ApiParam(value = "Book value", required = true) @RequestParam BigDecimal bookValue) {
        logger.info("REST request to create lost book fine: loanId={}, value={}", loanId, bookValue);
        FineDTO fine = fineService.createLostBookFine(loanId, bookValue);
        return new ResponseEntity<>(fine, HttpStatus.CREATED);
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get overdue fines")
    public ResponseEntity<Page<FineDTO>> getOverdueFines(Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<FineDTO> fines = fineService.getOverdueFines(validatedPageable);
        return ResponseEntity.ok(fines);
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get fine statistics")
    public ResponseEntity<Map<String, Object>> getFineStatistics() {
        LocalDateTime weekAgo = LocalDateTime.now().minusWeeks(1);
        LocalDateTime monthAgo = LocalDateTime.now().minusMonths(1);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("generatedThisWeek", fineService.getTotalFinesGeneratedSince(weekAgo));
        stats.put("generatedThisMonth", fineService.getTotalFinesGeneratedSince(monthAgo));
        stats.put("collectedThisWeek", fineService.getTotalFinesCollectedSince(weekAgo));
        stats.put("collectedThisMonth", fineService.getTotalFinesCollectedSince(monthAgo));
        
        return ResponseEntity.ok(stats);
    }
}
