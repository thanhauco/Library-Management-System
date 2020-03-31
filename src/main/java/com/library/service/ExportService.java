package com.library.service;

import java.util.List;
import java.util.Map;

/**
 * Service interface for data export operations.
 * 
 * Supports exporting data in various formats (CSV, Excel, PDF).
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface ExportService {

    /**
     * Exports books to CSV format.
     */
    byte[] exportBooksToCsv();

    /**
     * Exports books to Excel format.
     */
    byte[] exportBooksToExcel();

    /**
     * Exports users to CSV format.
     */
    byte[] exportUsersToCsv();

    /**
     * Exports users to Excel format.
     */
    byte[] exportUsersToExcel();

    /**
     * Exports loans to CSV format.
     */
    byte[] exportLoansToCsv(java.time.LocalDate startDate, java.time.LocalDate endDate);

    /**
     * Exports fines to CSV format.
     */
    byte[] exportFinesToCsv(java.time.LocalDate startDate, java.time.LocalDate endDate);

    /**
     * Exports generic data to CSV.
     */
    byte[] exportToCsv(List<Map<String, Object>> data, String[] headers);

    /**
     * Exports generic data to Excel.
     */
    byte[] exportToExcel(List<Map<String, Object>> data, String sheetName, String[] headers);

    /**
     * Gets the content type for a format.
     */
    String getContentType(String format);

    /**
     * Gets the file extension for a format.
     */
    String getFileExtension(String format);
}
