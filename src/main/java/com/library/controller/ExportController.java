package com.library.controller;

import com.library.service.ExportService;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * REST Controller for data export operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/export")
@Api(tags = "Export")
@PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
public class ExportController {

    private static final Logger logger = LoggerFactory.getLogger(ExportController.class);

    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    @GetMapping("/books/csv")
    @ApiOperation(value = "Export all books to CSV")
    public ResponseEntity<byte[]> exportBooksToCsv() {
        logger.info("Exporting books to CSV");
        byte[] data = exportService.exportBooksToCsv();
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=books.csv")
                .header(HttpHeaders.CONTENT_TYPE, exportService.getContentType("csv"))
                .body(data);
    }

    @GetMapping("/books/excel")
    @ApiOperation(value = "Export all books to Excel")
    public ResponseEntity<byte[]> exportBooksToExcel() {
        logger.info("Exporting books to Excel");
        byte[] data = exportService.exportBooksToExcel();
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=books.xlsx")
                .header(HttpHeaders.CONTENT_TYPE, exportService.getContentType("excel"))
                .body(data);
    }

    @GetMapping("/users/csv")
    @ApiOperation(value = "Export all users to CSV")
    public ResponseEntity<byte[]> exportUsersToCsv() {
        logger.info("Exporting users to CSV");
        byte[] data = exportService.exportUsersToCsv();
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=users.csv")
                .header(HttpHeaders.CONTENT_TYPE, exportService.getContentType("csv"))
                .body(data);
    }

    @GetMapping("/users/excel")
    @ApiOperation(value = "Export all users to Excel")
    public ResponseEntity<byte[]> exportUsersToExcel() {
        logger.info("Exporting users to Excel");
        byte[] data = exportService.exportUsersToExcel();
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=users.xlsx")
                .header(HttpHeaders.CONTENT_TYPE, exportService.getContentType("excel"))
                .body(data);
    }

    @GetMapping("/loans/csv")
    @ApiOperation(value = "Export loans to CSV")
    public ResponseEntity<byte[]> exportLoansToCsv(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        logger.info("Exporting loans to CSV from {} to {}", startDate, endDate);
        byte[] data = exportService.exportLoansToCsv(startDate, endDate);
        
        String filename = String.format("loans_%s_%s.csv", startDate, endDate);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .header(HttpHeaders.CONTENT_TYPE, exportService.getContentType("csv"))
                .body(data);
    }

    @GetMapping("/fines/csv")
    @ApiOperation(value = "Export fines to CSV")
    public ResponseEntity<byte[]> exportFinesToCsv(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        logger.info("Exporting fines to CSV from {} to {}", startDate, endDate);
        byte[] data = exportService.exportFinesToCsv(startDate, endDate);
        
        String filename = String.format("fines_%s_%s.csv", startDate, endDate);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .header(HttpHeaders.CONTENT_TYPE, exportService.getContentType("csv"))
                .body(data);
    }
}
