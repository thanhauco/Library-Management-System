package com.library.service;

import com.library.dto.DashboardStatsDTO;
import com.library.dto.ReportDTO;

import java.time.LocalDate;
import java.util.Map;

/**
 * Service interface for dashboard statistics and analytics.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface StatisticsService {

    /**
     * Gets comprehensive dashboard statistics.
     */
    DashboardStatsDTO getDashboardStats();

    /**
     * Gets loan statistics for a date range.
     */
    Map<String, Object> getLoanStatistics(LocalDate startDate, LocalDate endDate);

    /**
     * Gets fine/revenue statistics.
     */
    Map<String, Object> getFineStatistics(LocalDate startDate, LocalDate endDate);

    /**
     * Gets user activity statistics.
     */
    Map<String, Object> getUserStatistics(LocalDate startDate, LocalDate endDate);

    /**
     * Gets inventory statistics (books, categories).
     */
    Map<String, Object> getInventoryStatistics();

    /**
     * Gets top borrowed books.
     */
    java.util.List<DashboardStatsDTO.BookStatDTO> getTopBorrowedBooks(int limit);

    /**
     * Gets most active users.
     */
    java.util.List<DashboardStatsDTO.UserStatDTO> getMostActiveUsers(int limit);

    /**
     * Gets daily loan trend for the last N days.
     */
    java.util.List<DashboardStatsDTO.DailyStatDTO> getDailyLoanTrend(int days);

    /**
     * Gets category distribution.
     */
    Map<String, Long> getCategoryDistribution();
}
