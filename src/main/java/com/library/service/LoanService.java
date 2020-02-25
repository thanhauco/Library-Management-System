package com.library.service;

import com.library.dto.LoanCreateDTO;
import com.library.dto.LoanDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Loan management operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface LoanService {

    // ===========================
    // Core Operations
    // ===========================

    LoanDTO borrowBook(LoanCreateDTO createDTO);

    LoanDTO returnBook(Long loanId);

    LoanDTO renewLoan(Long loanId);

    Optional<LoanDTO> getLoanById(Long id);

    Page<LoanDTO> getAllLoans(Pageable pageable);

    // ===========================
    // User Operations
    // ===========================

    Page<LoanDTO> getLoansByUser(Long userId, Pageable pageable);

    List<LoanDTO> getActiveLoansForUser(Long userId);

    Page<LoanDTO> getLoanHistoryForUser(Long userId, Pageable pageable);

    long countActiveLoansForUser(Long userId);

    boolean canUserBorrowMore(Long userId);

    // ===========================
    // Book Operations
    // ===========================

    Page<LoanDTO> getLoansByBook(Long bookId, Pageable pageable);

    List<LoanDTO> getActiveLoansForBook(Long bookId);

    boolean isBookAvailable(Long bookId);

    // ===========================
    // Overdue Operations
    // ===========================

    Page<LoanDTO> getOverdueLoans(Pageable pageable);

    List<LoanDTO> getOverdueLoansForUser(Long userId);

    int markOverdueLoans();

    List<LoanDTO> getLoansDueSoon(int daysAhead);

    // ===========================
    // Fine Operations
    // ===========================

    void calculateFineForLoan(Long loanId);

    java.math.BigDecimal getTotalUnpaidFinesForUser(Long userId);

    // ===========================
    // Reporting
    // ===========================

    long countLoansSince(LocalDate since);

    long countReturnsSince(LocalDate since);

    Page<LoanDTO> getLoansByDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable);
}
