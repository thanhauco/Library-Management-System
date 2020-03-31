package com.library.service.impl;

import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.UserRepository;
import com.library.service.ExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of ExportService for data export operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional(readOnly = true)
public class ExportServiceImpl implements ExportService {

    private static final Logger logger = LoggerFactory.getLogger(ExportServiceImpl.class);

    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final LoanRepository loanRepository;

    public ExportServiceImpl(BookRepository bookRepository,
                            UserRepository userRepository,
                            LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    public byte[] exportBooksToCsv() {
        logger.info("Exporting books to CSV");
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(outputStream);
        
        // Header
        writer.println("ID,ISBN,Title,Author,Category,Publisher,Status,Available Copies");
        
        // Data
        bookRepository.findAll().forEach(book -> {
            writer.printf("%d,%s,\"%s\",\"%s\",\"%s\",\"%s\",%s,%d%n",
                    book.getId(),
                    book.getIsbn(),
                    escapeCsv(book.getTitle()),
                    book.getAuthors() != null ? "Multiple" : "",
                    book.getCategory() != null ? book.getCategory().getName() : "",
                    book.getPublisher() != null ? escapeCsv(book.getPublisher().getName()) : "",
                    book.getStatus(),
                    book.getAvailableCopies()
            );
        });
        
        writer.flush();
        return outputStream.toByteArray();
    }

    @Override
    public byte[] exportBooksToExcel() {
        logger.info("Exporting books to Excel");
        // For simplicity, returning CSV format with Excel-compatible UTF-8 BOM
        // In production, use Apache POI for proper Excel export
        byte[] csvData = exportBooksToCsv();
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] result = new byte[bom.length + csvData.length];
        System.arraycopy(bom, 0, result, 0, bom.length);
        System.arraycopy(csvData, 0, result, bom.length, csvData.length);
        return result;
    }

    @Override
    public byte[] exportUsersToCsv() {
        logger.info("Exporting users to CSV");
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(outputStream);
        
        // Header
        writer.println("ID,Username,Email,First Name,Last Name,Type,Status,Member ID");
        
        // Data
        userRepository.findAll().forEach(user -> {
            writer.printf("%d,%s,%s,\"%s\",\"%s\",%s,%s,%s%n",
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    escapeCsv(user.getFirstName()),
                    escapeCsv(user.getLastName()),
                    user.getUserType(),
                    user.getStatus(),
                    user.getMemberId() != null ? user.getMemberId() : ""
            );
        });
        
        writer.flush();
        return outputStream.toByteArray();
    }

    @Override
    public byte[] exportUsersToExcel() {
        logger.info("Exporting users to Excel");
        byte[] csvData = exportUsersToCsv();
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] result = new byte[bom.length + csvData.length];
        System.arraycopy(bom, 0, result, 0, bom.length);
        System.arraycopy(csvData, 0, result, bom.length, csvData.length);
        return result;
    }

    @Override
    public byte[] exportLoansToCsv(LocalDate startDate, LocalDate endDate) {
        logger.info("Exporting loans to CSV from {} to {}", startDate, endDate);
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(outputStream);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        // Header
        writer.println("ID,User,Book,Borrow Date,Due Date,Return Date,Status,Fine Amount");
        
        // Data
        loanRepository.findByBorrowDateRange(startDate, endDate, null).forEach(loan -> {
            writer.printf("%d,%s,\"%s\",%s,%s,%s,%s,%.2f%n",
                    loan.getId(),
                    loan.getUser().getUsername(),
                    escapeCsv(loan.getBook().getTitle()),
                    loan.getBorrowDate().format(formatter),
                    loan.getDueDate().format(formatter),
                    loan.getReturnDate() != null ? loan.getReturnDate().format(formatter) : "",
                    loan.getStatus(),
                    loan.getFineAmount() != null ? loan.getFineAmount() : 0
            );
        });
        
        writer.flush();
        return outputStream.toByteArray();
    }

    @Override
    public byte[] exportFinesToCsv(LocalDate startDate, LocalDate endDate) {
        logger.info("Exporting fines to CSV from {} to {}", startDate, endDate);
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(outputStream);
        
        // Header
        writer.println("ID,User,Type,Amount,Paid Amount,Status,Description");
        
        // Data would be fetched from FineRepository
        // Simplified for now
        
        writer.flush();
        return outputStream.toByteArray();
    }

    @Override
    public byte[] exportToCsv(List<Map<String, Object>> data, String[] headers) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(outputStream);
        
        // Header
        writer.println(String.join(",", headers));
        
        // Data
        for (Map<String, Object> row : data) {
            String line = Arrays.stream(headers)
                    .map(header -> {
                        Object value = row.get(header);
                        return value != null ? escapeCsv(value.toString()) : "";
                    })
                    .collect(Collectors.joining(","));
            writer.println(line);
        }
        
        writer.flush();
        return outputStream.toByteArray();
    }

    @Override
    public byte[] exportToExcel(List<Map<String, Object>> data, String sheetName, String[] headers) {
        // For simplicity, returning CSV with BOM
        // In production, use Apache POI
        byte[] csvData = exportToCsv(data, headers);
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] result = new byte[bom.length + csvData.length];
        System.arraycopy(bom, 0, result, 0, bom.length);
        System.arraycopy(csvData, 0, result, bom.length, csvData.length);
        return result;
    }

    @Override
    public String getContentType(String format) {
        switch (format.toLowerCase()) {
            case "csv":
                return "text/csv";
            case "excel":
            case "xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "pdf":
                return "application/pdf";
            default:
                return "application/octet-stream";
        }
    }

    @Override
    public String getFileExtension(String format) {
        switch (format.toLowerCase()) {
            case "csv":
                return ".csv";
            case "excel":
            case "xlsx":
                return ".xlsx";
            case "pdf":
                return ".pdf";
            default:
                return "";
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
// Fix: Add null checks
// Add: Export to PDF
