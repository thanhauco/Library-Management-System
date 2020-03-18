package com.library.service.impl;

import com.library.dto.DashboardStatsDTO;
import com.library.repository.*;
import com.library.service.StatisticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of StatisticsService for dashboard analytics.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional(readOnly = true)
public class StatisticsServiceImpl implements StatisticsService {

    private static final Logger logger = LoggerFactory.getLogger(StatisticsServiceImpl.class);

    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final PublisherRepository publisherRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final FineRepository fineRepository;

    public StatisticsServiceImpl(BookRepository bookRepository,
                                 UserRepository userRepository,
                                 AuthorRepository authorRepository,
                                 CategoryRepository categoryRepository,
                                 PublisherRepository publisherRepository,
                                 LoanRepository loanRepository,
                                 ReservationRepository reservationRepository,
                                 FineRepository fineRepository) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
        this.publisherRepository = publisherRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
        this.fineRepository = fineRepository;
    }

    @Override
    public DashboardStatsDTO getDashboardStats() {
        logger.debug("Generating dashboard statistics");
        
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusWeeks(1);
        LocalDate monthAgo = today.minusMonths(1);
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime weekAgoTime = weekAgo.atStartOfDay();
        LocalDateTime monthAgoTime = monthAgo.atStartOfDay();

        return DashboardStatsDTO.builder()
                // Overview stats
                .totalBooks(bookRepository.count())
                .availableBooks(bookRepository.countByStatusAndIsActiveTrue(com.library.entity.Book.BookStatus.AVAILABLE))
                .borrowedBooks(bookRepository.countByStatusAndIsActiveTrue(com.library.entity.Book.BookStatus.CHECKED_OUT))
                .totalUsers(userRepository.count())
                .activeUsers(userRepository.countActiveUsers())
                .totalAuthors(authorRepository.count())
                .totalCategories(categoryRepository.count())
                .totalPublishers(publisherRepository.count())
                
                // Loan stats
                .activeLoans(loanRepository.countByStatus(com.library.entity.Loan.LoanStatus.ACTIVE) +
                            loanRepository.countByStatus(com.library.entity.Loan.LoanStatus.RENEWED))
                .overdueLoans(loanRepository.countOverdueLoans(today))
                .loansToday(loanRepository.countLoansSince(today))
                .loansThisWeek(loanRepository.countLoansSince(weekAgo))
                .loansThisMonth(loanRepository.countLoansSince(monthAgo))
                .returnsToday(loanRepository.countReturnsSince(today))
                .returnsThisWeek(loanRepository.countReturnsSince(weekAgo))
                .returnsThisMonth(loanRepository.countReturnsSince(monthAgo))
                
                // Reservation stats
                .activeReservations(reservationRepository.countByStatus(com.library.entity.Reservation.ReservationStatus.PENDING))
                .readyForPickup(reservationRepository.countByStatus(com.library.entity.Reservation.ReservationStatus.READY))
                
                // Fine stats
                .finesCollectedToday(fineRepository.getTotalFinesCollectedSince(todayStart))
                .finesCollectedThisWeek(fineRepository.getTotalFinesCollectedSince(weekAgoTime))
                .finesCollectedThisMonth(fineRepository.getTotalFinesCollectedSince(monthAgoTime))
                
                // Top items
                .topBorrowedBooks(getTopBorrowedBooks(10))
                .mostActiveUsers(getMostActiveUsers(10))
                .dailyLoanTrend(getDailyLoanTrend(30))
                .categoryDistribution(getCategoryDistribution())
                
                .generatedAt(LocalDateTime.now())
                .build();
    }

    @Override
    public Map<String, Object> getLoanStatistics(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalLoans", loanRepository.countLoansSince(startDate));
        stats.put("totalReturns", loanRepository.countReturnsSince(startDate));
        stats.put("overdueCount", loanRepository.countOverdueLoans(LocalDate.now()));
        stats.put("averageLoanDuration", 14); // TODO: Calculate actual average
        
        return stats;
    }

    @Override
    public Map<String, Object> getFineStatistics(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalGenerated", fineRepository.getTotalFinesGeneratedSince(startDateTime));
        stats.put("totalCollected", fineRepository.getTotalFinesCollectedSince(startDateTime));
        stats.put("totalWaived", fineRepository.getTotalFinesWaivedSince(startDateTime));
        stats.put("pendingFines", fineRepository.countByStatus(com.library.entity.Fine.FineStatus.PENDING));
        
        return stats;
    }

    @Override
    public Map<String, Object> getUserStatistics(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalUsers", userRepository.count());
        stats.put("activeUsers", userRepository.countActiveUsers());
        stats.put("memberCount", userRepository.countByUserType(com.library.entity.User.UserType.MEMBER));
        stats.put("librarianCount", userRepository.countByUserType(com.library.entity.User.UserType.LIBRARIAN));
        
        return stats;
    }

    @Override
    public Map<String, Object> getInventoryStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalBooks", bookRepository.count());
        stats.put("availableBooks", bookRepository.countByStatusAndIsActiveTrue(com.library.entity.Book.BookStatus.AVAILABLE));
        stats.put("checkedOutBooks", bookRepository.countByStatusAndIsActiveTrue(com.library.entity.Book.BookStatus.CHECKED_OUT));
        stats.put("totalAuthors", authorRepository.count());
        stats.put("totalCategories", categoryRepository.count());
        stats.put("totalPublishers", publisherRepository.count());
        
        return stats;
    }

    @Override
    public List<DashboardStatsDTO.BookStatDTO> getTopBorrowedBooks(int limit) {
        List<Object[]> results = loanRepository.findMostBorrowedBooks(PageRequest.of(0, limit));
        return results.stream()
                .map(row -> {
                    Long bookId = (Long) row[0];
                    Long count = (Long) row[1];
                    return bookRepository.findById(bookId)
                            .map(book -> DashboardStatsDTO.BookStatDTO.builder()
                                    .bookId(bookId)
                                    .title(book.getTitle())
                                    .isbn(book.getIsbn())
                                    .borrowCount(count)
                                    .build())
                            .orElse(null);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<DashboardStatsDTO.UserStatDTO> getMostActiveUsers(int limit) {
        List<Object[]> results = loanRepository.findMostActiveUsers(PageRequest.of(0, limit));
        return results.stream()
                .map(row -> {
                    Long userId = (Long) row[0];
                    Long count = (Long) row[1];
                    return userRepository.findById(userId)
                            .map(user -> DashboardStatsDTO.UserStatDTO.builder()
                                    .userId(userId)
                                    .username(user.getUsername())
                                    .fullName(user.getFullName())
                                    .loanCount(count)
                                    .build())
                            .orElse(null);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<DashboardStatsDTO.DailyStatDTO> getDailyLoanTrend(int days) {
        List<DashboardStatsDTO.DailyStatDTO> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            // Simplified - in real implementation, use proper date range queries
            trend.add(DashboardStatsDTO.DailyStatDTO.builder()
                    .date(date)
                    .loans(0L) // TODO: Implement daily counting
                    .returns(0L)
                    .build());
        }
        
        return trend;
    }

    @Override
    public Map<String, Long> getCategoryDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        categoryRepository.findAll().forEach(category -> {
            long bookCount = bookRepository.countByCategoryIdAndIsActiveTrue(category.getId());
            if (bookCount > 0) {
                distribution.put(category.getName(), bookCount);
            }
        });
        return distribution;
    }
}
// Improvement: Add pagination to stats
