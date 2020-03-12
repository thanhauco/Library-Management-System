package com.library.repository;

import com.library.entity.Fine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Fine entity operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface FineRepository extends JpaRepository<Fine, Long> {

    // ===========================
    // Basic Finders
    // ===========================

    @Query("SELECT f FROM Fine f LEFT JOIN FETCH f.user LEFT JOIN FETCH f.loan WHERE f.id = :id")
    Optional<Fine> findByIdWithDetails(@Param("id") Long id);

    Page<Fine> findByStatus(Fine.FineStatus status, Pageable pageable);

    List<Fine> findByStatusIn(List<Fine.FineStatus> statuses);

    Page<Fine> findByFineType(Fine.FineType fineType, Pageable pageable);

    // ===========================
    // User-based Queries
    // ===========================

    @Query("SELECT f FROM Fine f WHERE f.user.id = :userId AND f.isActive = true")
    Page<Fine> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT f FROM Fine f WHERE f.user.id = :userId AND f.status IN ('PENDING', 'PARTIALLY_PAID')")
    List<Fine> findUnpaidFinesByUser(@Param("userId") Long userId);

    @Query("SELECT f FROM Fine f WHERE f.user.id = :userId AND f.status = 'PENDING'")
    List<Fine> findPendingFinesByUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(f) FROM Fine f WHERE f.user.id = :userId AND f.status IN ('PENDING', 'PARTIALLY_PAID')")
    long countUnpaidFinesByUser(@Param("userId") Long userId);

    @Query("SELECT f FROM Fine f WHERE f.user.id = :userId ORDER BY f.createdAt DESC")
    Page<Fine> findFineHistoryByUser(@Param("userId") Long userId, Pageable pageable);

    // ===========================
    // Balance Queries
    // ===========================

    @Query("SELECT COALESCE(SUM(f.amount - COALESCE(f.amountPaid, 0) - COALESCE(f.waivedAmount, 0)), 0) " +
           "FROM Fine f WHERE f.user.id = :userId AND f.status IN ('PENDING', 'PARTIALLY_PAID', 'PARTIALLY_WAIVED')")
    BigDecimal getTotalOutstandingByUser(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(f.amountPaid), 0) FROM Fine f WHERE f.user.id = :userId")
    BigDecimal getTotalPaidByUser(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(f.waivedAmount), 0) FROM Fine f WHERE f.user.id = :userId")
    BigDecimal getTotalWaivedByUser(@Param("userId") Long userId);

    // ===========================
    // Loan-based Queries
    // ===========================

    @Query("SELECT f FROM Fine f WHERE f.loan.id = :loanId")
    List<Fine> findByLoanId(@Param("loanId") Long loanId);

    Optional<Fine> findByLoanIdAndFineType(Long loanId, Fine.FineType fineType);

    // ===========================
    // Overdue Fines
    // ===========================

    @Query("SELECT f FROM Fine f WHERE f.dueDate < :today AND f.status IN ('PENDING', 'PARTIALLY_PAID')")
    List<Fine> findOverdueFines(@Param("today") LocalDate today);

    @Query("SELECT f FROM Fine f WHERE f.dueDate < :today AND f.status IN ('PENDING', 'PARTIALLY_PAID')")
    Page<Fine> findOverdueFines(@Param("today") LocalDate today, Pageable pageable);

    // ===========================
    // Date Range Queries
    // ===========================

    @Query("SELECT f FROM Fine f WHERE f.createdAt BETWEEN :startDate AND :endDate")
    Page<Fine> findByCreatedDateRange(@Param("startDate") java.time.LocalDateTime startDate, 
                                       @Param("endDate") java.time.LocalDateTime endDate, 
                                       Pageable pageable);

    @Query("SELECT f FROM Fine f WHERE f.paidDate BETWEEN :startDate AND :endDate")
    Page<Fine> findByPaidDateRange(@Param("startDate") java.time.LocalDateTime startDate, 
                                    @Param("endDate") java.time.LocalDateTime endDate, 
                                    Pageable pageable);

    // ===========================
    // Statistics Queries
    // ===========================

    @Query("SELECT COUNT(f) FROM Fine f WHERE f.status = :status")
    long countByStatus(@Param("status") Fine.FineStatus status);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM Fine f WHERE f.createdAt >= :since")
    BigDecimal getTotalFinesGeneratedSince(@Param("since") java.time.LocalDateTime since);

    @Query("SELECT COALESCE(SUM(f.amountPaid), 0) FROM Fine f WHERE f.paidDate >= :since")
    BigDecimal getTotalFinesCollectedSince(@Param("since") java.time.LocalDateTime since);

    @Query("SELECT COALESCE(SUM(f.waivedAmount), 0) FROM Fine f WHERE f.waivedDate >= :since")
    BigDecimal getTotalFinesWaivedSince(@Param("since") java.time.LocalDateTime since);

    @Query("SELECT f.fineType, COUNT(f), SUM(f.amount) FROM Fine f GROUP BY f.fineType")
    List<Object[]> getFineStatisticsByType();

    // ===========================
    // Waiver Queries
    // ===========================

    @Query("SELECT f FROM Fine f WHERE f.waivedBy IS NOT NULL ORDER BY f.waivedDate DESC")
    Page<Fine> findWaivedFines(Pageable pageable);

    @Query("SELECT f FROM Fine f WHERE f.waivedBy.id = :userId ORDER BY f.waivedDate DESC")
    Page<Fine> findFinesWaivedByUser(@Param("userId") Long userId, Pageable pageable);

    // ===========================
    // Batch Operations
    // ===========================

    List<Fine> findByIdIn(List<Long> ids);
}
