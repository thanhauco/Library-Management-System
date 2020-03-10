package com.library.service;

import com.library.dto.FineDTO;
import com.library.dto.FinePaymentDTO;
import com.library.entity.Fine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Fine management operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface FineService {

    // ===========================
    // Core Operations
    // ===========================

    FineDTO createFine(Long userId, Long loanId, BigDecimal amount, Fine.FineType type, String description);

    Optional<FineDTO> getFineById(Long id);

    Page<FineDTO> getAllFines(Pageable pageable);

    Page<FineDTO> getFinesByStatus(Fine.FineStatus status, Pageable pageable);

    // ===========================
    // User Operations
    // ===========================

    Page<FineDTO> getFinesByUser(Long userId, Pageable pageable);

    List<FineDTO> getUnpaidFinesForUser(Long userId);

    Page<FineDTO> getFineHistoryForUser(Long userId, Pageable pageable);

    BigDecimal getTotalOutstandingForUser(Long userId);

    boolean hasOutstandingFines(Long userId);

    // ===========================
    // Payment Operations
    // ===========================

    FineDTO recordPayment(FinePaymentDTO paymentDTO);

    FineDTO recordFullPayment(Long fineId, String paymentMethod, String transactionReference);

    // ===========================
    // Waiver Operations
    // ===========================

    FineDTO waiveFine(Long fineId, BigDecimal waiveAmount, String reason);

    FineDTO waiveFullFine(Long fineId, String reason);

    // ===========================
    // Loan-related Operations
    // ===========================

    List<FineDTO> getFinesByLoan(Long loanId);

    FineDTO createOverdueFine(Long loanId);

    FineDTO createLostBookFine(Long loanId, BigDecimal bookValue);

    // ===========================
    // Reporting
    // ===========================

    BigDecimal getTotalFinesGeneratedSince(java.time.LocalDateTime since);

    BigDecimal getTotalFinesCollectedSince(java.time.LocalDateTime since);

    Page<FineDTO> getOverdueFines(Pageable pageable);
}
