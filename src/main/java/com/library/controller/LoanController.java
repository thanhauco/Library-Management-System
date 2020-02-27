package com.library.controller;

import com.library.dto.LoanCreateDTO;
import com.library.dto.LoanDTO;
import com.library.exception.ResourceNotFoundException;
import com.library.service.LoanService;
import com.library.util.PageableUtils;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Loan (borrowing) operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/loans")
@Api(tags = "Loans")
@Validated
public class LoanController {

    private static final Logger logger = LoggerFactory.getLogger(LoanController.class);

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Borrow a book", notes = "Creates a new loan for a user borrowing a book")
    @ApiResponses({
            @ApiResponse(code = 201, message = "Book borrowed successfully"),
            @ApiResponse(code = 400, message = "Invalid request or book not available")
    })
    public ResponseEntity<LoanDTO> borrowBook(@Valid @RequestBody LoanCreateDTO createDTO) {
        logger.info("REST request to borrow book: user={}, book={}", createDTO.getUserId(), createDTO.getBookId());
        LoanDTO loan = loanService.borrowBook(createDTO);
        return new ResponseEntity<>(loan, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Return a book", notes = "Marks a loan as returned")
    public ResponseEntity<LoanDTO> returnBook(
            @ApiParam(value = "Loan ID", required = true) @PathVariable Long id) {
        logger.info("REST request to return book: loanId={}", id);
        LoanDTO loan = loanService.returnBook(id);
        return ResponseEntity.ok(loan);
    }

    @PostMapping("/{id}/renew")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Renew a loan", notes = "Extends the due date for a loan")
    public ResponseEntity<LoanDTO> renewLoan(
            @ApiParam(value = "Loan ID", required = true) @PathVariable Long id) {
        logger.info("REST request to renew loan: loanId={}", id);
        LoanDTO loan = loanService.renewLoan(id);
        return ResponseEntity.ok(loan);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get loan by ID")
    public ResponseEntity<LoanDTO> getLoanById(
            @ApiParam(value = "Loan ID", required = true) @PathVariable Long id) {
        return loanService.getLoanById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "id", id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get all loans", notes = "Retrieves all loans with pagination")
    public ResponseEntity<Page<LoanDTO>> getAllLoans(Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<LoanDTO> loans = loanService.getAllLoans(validatedPageable);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get loans by user")
    public ResponseEntity<Page<LoanDTO>> getLoansByUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long userId,
            Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<LoanDTO> loans = loanService.getLoansByUser(userId, validatedPageable);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/user/{userId}/active")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get active loans for user")
    public ResponseEntity<List<LoanDTO>> getActiveLoansForUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long userId) {
        List<LoanDTO> loans = loanService.getActiveLoansForUser(userId);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/user/{userId}/history")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get loan history for user")
    public ResponseEntity<Page<LoanDTO>> getLoanHistoryForUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long userId,
            Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<LoanDTO> loans = loanService.getLoanHistoryForUser(userId, validatedPageable);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/book/{bookId}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get loans by book")
    public ResponseEntity<Page<LoanDTO>> getLoansByBook(
            @ApiParam(value = "Book ID", required = true) @PathVariable Long bookId,
            Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<LoanDTO> loans = loanService.getLoansByBook(bookId, validatedPageable);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get overdue loans")
    public ResponseEntity<Page<LoanDTO>> getOverdueLoans(Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<LoanDTO> loans = loanService.getOverdueLoans(validatedPageable);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/user/{userId}/overdue")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get overdue loans for user")
    public ResponseEntity<List<LoanDTO>> getOverdueLoansForUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long userId) {
        List<LoanDTO> loans = loanService.getOverdueLoansForUser(userId);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/due-soon")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get loans due soon")
    public ResponseEntity<List<LoanDTO>> getLoansDueSoon(
            @ApiParam(value = "Days ahead to check", defaultValue = "3") 
            @RequestParam(defaultValue = "3") int days) {
        List<LoanDTO> loans = loanService.getLoansDueSoon(days);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get loans by date range")
    public ResponseEntity<Page<LoanDTO>> getLoansByDateRange(
            @ApiParam(value = "Start date", required = true) 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @ApiParam(value = "End date", required = true) 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<LoanDTO> loans = loanService.getLoansByDateRange(startDate, endDate, validatedPageable);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/user/{userId}/can-borrow")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Check if user can borrow more books")
    public ResponseEntity<Map<String, Object>> canUserBorrowMore(
            @ApiParam(value = "User ID", required = true) @PathVariable Long userId) {
        boolean canBorrow = loanService.canUserBorrowMore(userId);
        long activeLoans = loanService.countActiveLoansForUser(userId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("canBorrow", canBorrow);
        response.put("activeLoans", activeLoans);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/book/{bookId}/available")
    @ApiOperation(value = "Check if book is available for borrowing")
    public ResponseEntity<Map<String, Boolean>> isBookAvailable(
            @ApiParam(value = "Book ID", required = true) @PathVariable Long bookId) {
        boolean available = loanService.isBookAvailable(bookId);
        Map<String, Boolean> response = new HashMap<>();
        response.put("available", available);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/mark-overdue")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Mark all overdue loans", notes = "Updates status of all overdue loans")
    public ResponseEntity<Map<String, Object>> markOverdueLoans() {
        int count = loanService.markOverdueLoans();
        Map<String, Object> response = new HashMap<>();
        response.put("markedAsOverdue", count);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Get loan statistics")
    public ResponseEntity<Map<String, Object>> getLoanStatistics() {
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusWeeks(1);
        LocalDate monthAgo = today.minusMonths(1);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("loansThisWeek", loanService.countLoansSince(weekAgo));
        stats.put("loansThisMonth", loanService.countLoansSince(monthAgo));
        stats.put("returnsThisWeek", loanService.countReturnsSince(weekAgo));
        stats.put("returnsThisMonth", loanService.countReturnsSince(monthAgo));
        
        return ResponseEntity.ok(stats);
    }
}
