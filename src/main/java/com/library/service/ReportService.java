package com.library.service;

import com.library.dto.ReportDTO;

import java.time.LocalDate;

/**
 * Service interface for report generation.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface ReportService {

    /**
     * Generates a loan report for the specified period.
     */
    ReportDTO generateLoanReport(LocalDate startDate, LocalDate endDate);

    /**
     * Generates a fine/financial report.
     */
    ReportDTO generateFineReport(LocalDate startDate, LocalDate endDate);

    /**
     * Generates a user activity report.
     */
    ReportDTO generateUserActivityReport(LocalDate startDate, LocalDate endDate);

    /**
     * Generates an inventory report.
     */
    ReportDTO generateInventoryReport();

    /**
     * Generates an overdue report.
     */
    ReportDTO generateOverdueReport();

    /**
     * Generates a popular books report.
     */
    ReportDTO generatePopularBooksReport(LocalDate startDate, LocalDate endDate, int limit);

    /**
     * Generates a category statistics report.
     */
    ReportDTO generateCategoryReport();

    /**
     * Exports a report to a specific format.
     */
    byte[] exportReport(ReportDTO report, String format);
}
