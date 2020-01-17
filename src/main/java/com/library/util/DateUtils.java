package com.library.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for date and time operations.
 * 
 * Provides common date formatting, parsing, and calculation methods
 * used throughout the library management system.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public final class DateUtils {

    private DateUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /** Standard date format pattern */
    public static final String DATE_PATTERN = "yyyy-MM-dd";
    
    /** Standard date-time format pattern */
    public static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    
    /** Display date format pattern */
    public static final String DISPLAY_DATE_PATTERN = "MMMM d, yyyy";
    
    /** ISO date-time formatter */
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);
    
    /** ISO date-time formatter */
    public static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern(DATETIME_PATTERN);
    
    /** Display date formatter */
    public static final DateTimeFormatter DISPLAY_FORMATTER = DateTimeFormatter.ofPattern(DISPLAY_DATE_PATTERN);

    /**
     * Formats a LocalDate to a string using the standard date pattern.
     * 
     * @param date the date to format
     * @return formatted date string, or null if date is null
     */
    public static String formatDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(DATE_FORMATTER);
    }

    /**
     * Formats a LocalDateTime to a string using the standard datetime pattern.
     * 
     * @param dateTime the date-time to format
     * @return formatted date-time string, or null if dateTime is null
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DATETIME_FORMATTER);
    }

    /**
     * Formats a LocalDate for display purposes.
     * 
     * @param date the date to format
     * @return display-formatted date string (e.g., "September 15, 2020")
     */
    public static String formatForDisplay(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(DISPLAY_FORMATTER);
    }

    /**
     * Parses a date string to LocalDate.
     * 
     * @param dateString the date string to parse
     * @return parsed LocalDate, or null if parsing fails
     */
    public static LocalDate parseDate(String dateString) {
        if (dateString == null || dateString.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(dateString, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Parses a date-time string to LocalDateTime.
     * 
     * @param dateTimeString the date-time string to parse
     * @return parsed LocalDateTime, or null if parsing fails
     */
    public static LocalDateTime parseDateTime(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateTimeString, DATETIME_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Calculates the number of days between two dates.
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return number of days between the dates
     */
    public static long daysBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    /**
     * Calculates the due date for a book loan.
     * 
     * @param borrowDate the date the book was borrowed
     * @param loanPeriodDays the loan period in days
     * @return the due date
     */
    public static LocalDate calculateDueDate(LocalDate borrowDate, int loanPeriodDays) {
        if (borrowDate == null) {
            borrowDate = LocalDate.now();
        }
        return borrowDate.plusDays(loanPeriodDays);
    }

    /**
     * Checks if a date is overdue (past today's date).
     * 
     * @param dueDate the due date to check
     * @return true if the due date is in the past
     */
    public static boolean isOverdue(LocalDate dueDate) {
        if (dueDate == null) {
            return false;
        }
        return dueDate.isBefore(LocalDate.now());
    }

    /**
     * Calculates the number of overdue days.
     * 
     * @param dueDate the due date
     * @return number of days overdue, or 0 if not overdue
     */
    public static long calculateOverdueDays(LocalDate dueDate) {
        if (dueDate == null || !isOverdue(dueDate)) {
            return 0;
        }
        return daysBetween(dueDate, LocalDate.now());
    }

    /**
     * Gets the start of the current day.
     * 
     * @return LocalDateTime at midnight today
     */
    public static LocalDateTime getStartOfToday() {
        return LocalDate.now().atStartOfDay();
    }

    /**
     * Gets the end of the current day.
     * 
     * @return LocalDateTime at 23:59:59.999999999 today
     */
    public static LocalDateTime getEndOfToday() {
        return LocalDate.now().atTime(23, 59, 59, 999999999);
    }

    /**
     * Checks if a date is today.
     * 
     * @param date the date to check
     * @return true if the date is today
     */
    public static boolean isToday(LocalDate date) {
        if (date == null) {
            return false;
        }
        return date.equals(LocalDate.now());
    }

    /**
     * Checks if a date is in the future.
     * 
     * @param date the date to check
     * @return true if the date is after today
     */
    public static boolean isFuture(LocalDate date) {
        if (date == null) {
            return false;
        }
        return date.isAfter(LocalDate.now());
    }

    /**
     * Checks if a date is in the past.
     * 
     * @param date the date to check
     * @return true if the date is before today
     */
    public static boolean isPast(LocalDate date) {
        if (date == null) {
            return false;
        }
        return date.isBefore(LocalDate.now());
    }
}
