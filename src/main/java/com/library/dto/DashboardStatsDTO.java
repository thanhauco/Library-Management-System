package com.library.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO for dashboard statistics and analytics.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Dashboard statistics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDTO {

    // ===========================
    // Overview Stats
    // ===========================
    
    @ApiModelProperty(value = "Total number of books in library")
    private Long totalBooks;

    @ApiModelProperty(value = "Total number of available books")
    private Long availableBooks;

    @ApiModelProperty(value = "Total number of borrowed books")
    private Long borrowedBooks;

    @ApiModelProperty(value = "Total number of registered users")
    private Long totalUsers;

    @ApiModelProperty(value = "Total number of active users")
    private Long activeUsers;

    @ApiModelProperty(value = "Total number of authors")
    private Long totalAuthors;

    @ApiModelProperty(value = "Total number of categories")
    private Long totalCategories;

    @ApiModelProperty(value = "Total number of publishers")
    private Long totalPublishers;

    // ===========================
    // Loan Stats
    // ===========================

    @ApiModelProperty(value = "Active loans count")
    private Long activeLoans;

    @ApiModelProperty(value = "Overdue loans count")
    private Long overdueLoans;

    @ApiModelProperty(value = "Loans today")
    private Long loansToday;

    @ApiModelProperty(value = "Loans this week")
    private Long loansThisWeek;

    @ApiModelProperty(value = "Loans this month")
    private Long loansThisMonth;

    @ApiModelProperty(value = "Returns today")
    private Long returnsToday;

    @ApiModelProperty(value = "Returns this week")
    private Long returnsThisWeek;

    @ApiModelProperty(value = "Returns this month")
    private Long returnsThisMonth;

    // ===========================
    // Reservation Stats
    // ===========================

    @ApiModelProperty(value = "Active reservations")
    private Long activeReservations;

    @ApiModelProperty(value = "Reservations ready for pickup")
    private Long readyForPickup;

    // ===========================
    // Fine Stats
    // ===========================

    @ApiModelProperty(value = "Total outstanding fines")
    private BigDecimal totalOutstandingFines;

    @ApiModelProperty(value = "Fines collected today")
    private BigDecimal finesCollectedToday;

    @ApiModelProperty(value = "Fines collected this week")
    private BigDecimal finesCollectedThisWeek;

    @ApiModelProperty(value = "Fines collected this month")
    private BigDecimal finesCollectedThisMonth;

    // ===========================
    // User Stats
    // ===========================

    @ApiModelProperty(value = "New users today")
    private Long newUsersToday;

    @ApiModelProperty(value = "New users this week")
    private Long newUsersThisWeek;

    @ApiModelProperty(value = "New users this month")
    private Long newUsersThisMonth;

    // ===========================
    // Activity Trends
    // ===========================

    @ApiModelProperty(value = "Daily loan counts for the last 30 days")
    private List<DailyStatDTO> dailyLoanTrend;

    @ApiModelProperty(value = "Top borrowed books")
    private List<BookStatDTO> topBorrowedBooks;

    @ApiModelProperty(value = "Most active users")
    private List<UserStatDTO> mostActiveUsers;

    @ApiModelProperty(value = "Category distribution")
    private Map<String, Long> categoryDistribution;

    @ApiModelProperty(value = "Timestamp of statistics generation")
    private LocalDateTime generatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DailyStatDTO {
        private LocalDate date;
        private Long loans;
        private Long returns;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookStatDTO {
        private Long bookId;
        private String title;
        private String isbn;
        private Long borrowCount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserStatDTO {
        private Long userId;
        private String username;
        private String fullName;
        private Long loanCount;
    }
}
