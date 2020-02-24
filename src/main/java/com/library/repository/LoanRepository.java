package com.library.repository;

import com.library.entity.Loan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Loan entity operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface LoanRepository extends JpaRepository<Loan, Long>, JpaSpecificationExecutor<Loan> {

    // ===========================
    // Basic Finders
    // ===========================

    @Query("SELECT l FROM Loan l LEFT JOIN FETCH l.user LEFT JOIN FETCH l.book WHERE l.id = :id")
    Optional<Loan> findByIdWithDetails(@Param("id") Long id);

    Page<Loan> findByStatus(Loan.LoanStatus status, Pageable pageable);

    List<Loan> findByStatusIn(List<Loan.LoanStatus> statuses);

    // ===========================
    // User-based Queries
    // ===========================

    @Query("SELECT l FROM Loan l WHERE l.user.id = :userId AND l.isActive = true")
    Page<Loan> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT l FROM Loan l WHERE l.user.id = :userId AND l.status = :status")
    Page<Loan> findByUserIdAndStatus(@Param("userId") Long userId, 
                                      @Param("status") Loan.LoanStatus status, 
                                      Pageable pageable);

    @Query("SELECT l FROM Loan l WHERE l.user.id = :userId AND l.status IN ('ACTIVE', 'RENEWED', 'OVERDUE')")
    List<Loan> findActiveLoansForUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.user.id = :userId AND l.status IN ('ACTIVE', 'RENEWED', 'OVERDUE')")
    long countActiveLoansByUser(@Param("userId") Long userId);

    @Query("SELECT l FROM Loan l WHERE l.user.id = :userId ORDER BY l.borrowDate DESC")
    Page<Loan> findLoanHistoryByUser(@Param("userId") Long userId, Pageable pageable);

    // ===========================
    // Book-based Queries
    // ===========================

    @Query("SELECT l FROM Loan l WHERE l.book.id = :bookId AND l.isActive = true")
    Page<Loan> findByBookId(@Param("bookId") Long bookId, Pageable pageable);

    @Query("SELECT l FROM Loan l WHERE l.book.id = :bookId AND l.status IN ('ACTIVE', 'RENEWED', 'OVERDUE')")
    List<Loan> findActiveLoansForBook(@Param("bookId") Long bookId);

    @Query("SELECT l FROM Loan l WHERE l.book.id = :bookId AND l.user.id = :userId AND l.status IN ('ACTIVE', 'RENEWED')")
    Optional<Loan> findActiveLoanForUserAndBook(@Param("userId") Long userId, @Param("bookId") Long bookId);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.book.id = :bookId AND l.status IN ('ACTIVE', 'RENEWED', 'OVERDUE')")
    long countActiveLoansByBook(@Param("bookId") Long bookId);

    // ===========================
    // Overdue Queries
    // ===========================

    @Query("SELECT l FROM Loan l WHERE l.dueDate < :today AND l.status IN ('ACTIVE', 'RENEWED')")
    List<Loan> findOverdueLoans(@Param("today") LocalDate today);

    @Query("SELECT l FROM Loan l WHERE l.dueDate < :today AND l.status IN ('ACTIVE', 'RENEWED')")
    Page<Loan> findOverdueLoans(@Param("today") LocalDate today, Pageable pageable);

    @Query("SELECT l FROM Loan l WHERE l.user.id = :userId AND l.dueDate < :today AND l.status IN ('ACTIVE', 'RENEWED')")
    List<Loan> findOverdueLoansByUser(@Param("userId") Long userId, @Param("today") LocalDate today);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.dueDate < :today AND l.status IN ('ACTIVE', 'RENEWED')")
    long countOverdueLoans(@Param("today") LocalDate today);

    @Modifying
    @Query("UPDATE Loan l SET l.status = 'OVERDUE' WHERE l.dueDate < :today AND l.status IN ('ACTIVE', 'RENEWED')")
    int markOverdueLoans(@Param("today") LocalDate today);

    // ===========================
    // Due Soon Queries
    // ===========================

    @Query("SELECT l FROM Loan l WHERE l.dueDate BETWEEN :today AND :endDate AND l.status IN ('ACTIVE', 'RENEWED')")
    List<Loan> findLoansDueSoon(@Param("today") LocalDate today, @Param("endDate") LocalDate endDate);

    @Query("SELECT l FROM Loan l WHERE l.dueDate = :date AND l.status IN ('ACTIVE', 'RENEWED') AND l.notificationSent = false")
    List<Loan> findLoansForDueDateNotification(@Param("date") LocalDate date);

    // ===========================
    // Date Range Queries
    // ===========================

    @Query("SELECT l FROM Loan l WHERE l.borrowDate BETWEEN :startDate AND :endDate")
    Page<Loan> findByBorrowDateRange(@Param("startDate") LocalDate startDate, 
                                      @Param("endDate") LocalDate endDate, 
                                      Pageable pageable);

    @Query("SELECT l FROM Loan l WHERE l.returnDate BETWEEN :startDate AND :endDate")
    Page<Loan> findByReturnDateRange(@Param("startDate") LocalDate startDate, 
                                      @Param("endDate") LocalDate endDate, 
                                      Pageable pageable);

    // ===========================
    // Statistics Queries
    // ===========================

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.status = :status")
    long countByStatus(@Param("status") Loan.LoanStatus status);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.borrowDate >= :since")
    long countLoansSince(@Param("since") LocalDate since);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.returnDate >= :since")
    long countReturnsSince(@Param("since") LocalDate since);

    @Query("SELECT l.book.id, COUNT(l) as loanCount FROM Loan l GROUP BY l.book.id ORDER BY loanCount DESC")
    List<Object[]> findMostBorrowedBooks(Pageable pageable);

    @Query("SELECT l.user.id, COUNT(l) as loanCount FROM Loan l GROUP BY l.user.id ORDER BY loanCount DESC")
    List<Object[]> findMostActiveUsers(Pageable pageable);

    // ===========================
    // Fine-related Queries
    // ===========================

    @Query("SELECT l FROM Loan l WHERE l.fineAmount > 0 AND l.finePaid = false")
    Page<Loan> findLoansWithUnpaidFines(Pageable pageable);

    @Query("SELECT l FROM Loan l WHERE l.user.id = :userId AND l.fineAmount > 0 AND l.finePaid = false")
    List<Loan> findUnpaidFinesByUser(@Param("userId") Long userId);

    @Query("SELECT SUM(l.fineAmount) FROM Loan l WHERE l.user.id = :userId AND l.finePaid = false")
    java.math.BigDecimal getTotalUnpaidFinesByUser(@Param("userId") Long userId);

    // ===========================
    // Batch Operations
    // ===========================

    List<Loan> findByIdIn(List<Long> ids);

    @Modifying
    @Query("UPDATE Loan l SET l.notificationSent = true WHERE l.id IN :ids")
    int markNotificationSent(@Param("ids") List<Long> ids);

    @Modifying
    @Query("UPDATE Loan l SET l.overdueNotificationSent = true WHERE l.id IN :ids")
    int markOverdueNotificationSent(@Param("ids") List<Long> ids);
}
