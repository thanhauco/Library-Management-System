package com.library.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.ISBNValidator;

/**
 * Utility class for ISBN validation and formatting.
 * 
 * Supports both ISBN-10 and ISBN-13 formats, including validation,
 * conversion, and formatting operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public final class IsbnValidator {

    private IsbnValidator() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /** Apache Commons ISBN Validator instance */
    private static final ISBNValidator VALIDATOR = ISBNValidator.getInstance();

    /** Regular expression for ISBN-10 format */
    private static final String ISBN_10_PATTERN = "^(?:\\d[- ]*){9}[\\dXx]$";
    
    /** Regular expression for ISBN-13 format */
    private static final String ISBN_13_PATTERN = "^(?:\\d[- ]*){13}$";

    /**
     * Validates an ISBN string (supports both ISBN-10 and ISBN-13).
     * 
     * @param isbn the ISBN string to validate
     * @return true if the ISBN is valid
     */
    public static boolean isValid(String isbn) {
        if (StringUtils.isBlank(isbn)) {
            return false;
        }
        
        String cleanIsbn = cleanIsbn(isbn);
        return VALIDATOR.isValid(cleanIsbn);
    }

    /**
     * Validates an ISBN-10 string.
     * 
     * @param isbn the ISBN-10 string to validate
     * @return true if the ISBN-10 is valid
     */
    public static boolean isValidIsbn10(String isbn) {
        if (StringUtils.isBlank(isbn)) {
            return false;
        }
        
        String cleanIsbn = cleanIsbn(isbn);
        return VALIDATOR.isValidISBN10(cleanIsbn);
    }

    /**
     * Validates an ISBN-13 string.
     * 
     * @param isbn the ISBN-13 string to validate
     * @return true if the ISBN-13 is valid
     */
    public static boolean isValidIsbn13(String isbn) {
        if (StringUtils.isBlank(isbn)) {
            return false;
        }
        
        String cleanIsbn = cleanIsbn(isbn);
        return VALIDATOR.isValidISBN13(cleanIsbn);
    }

    /**
     * Converts an ISBN-10 to ISBN-13 format.
     * 
     * @param isbn10 the ISBN-10 to convert
     * @return the ISBN-13 equivalent, or null if invalid
     */
    public static String convertToIsbn13(String isbn10) {
        if (!isValidIsbn10(isbn10)) {
            return null;
        }
        
        String cleanIsbn = cleanIsbn(isbn10);
        return VALIDATOR.convertToISBN13(cleanIsbn);
    }

    /**
     * Formats an ISBN with standard hyphenation.
     * 
     * @param isbn the ISBN to format
     * @return formatted ISBN, or original if cannot be formatted
     */
    public static String format(String isbn) {
        if (StringUtils.isBlank(isbn)) {
            return isbn;
        }
        
        String cleanIsbn = cleanIsbn(isbn);
        
        if (cleanIsbn.length() == 10) {
            return formatIsbn10(cleanIsbn);
        } else if (cleanIsbn.length() == 13) {
            return formatIsbn13(cleanIsbn);
        }
        
        return isbn;
    }

    /**
     * Formats an ISBN-10 with hyphens.
     * 
     * @param isbn10 the ISBN-10 to format (must be 10 characters, no hyphens)
     * @return formatted ISBN-10 (e.g., "0-13-468599-1")
     */
    private static String formatIsbn10(String isbn10) {
        if (isbn10 == null || isbn10.length() != 10) {
            return isbn10;
        }
        
        // Simple format: X-XX-XXXXXX-X
        return String.format("%s-%s-%s-%s",
                isbn10.substring(0, 1),
                isbn10.substring(1, 3),
                isbn10.substring(3, 9),
                isbn10.substring(9, 10));
    }

    /**
     * Formats an ISBN-13 with hyphens.
     * 
     * @param isbn13 the ISBN-13 to format (must be 13 characters, no hyphens)
     * @return formatted ISBN-13 (e.g., "978-0-13-468599-1")
     */
    private static String formatIsbn13(String isbn13) {
        if (isbn13 == null || isbn13.length() != 13) {
            return isbn13;
        }
        
        // Simple format: XXX-X-XX-XXXXXX-X
        return String.format("%s-%s-%s-%s-%s",
                isbn13.substring(0, 3),
                isbn13.substring(3, 4),
                isbn13.substring(4, 6),
                isbn13.substring(6, 12),
                isbn13.substring(12, 13));
    }

    /**
     * Removes all non-alphanumeric characters from an ISBN string.
     * 
     * @param isbn the ISBN to clean
     * @return cleaned ISBN string
     */
    public static String cleanIsbn(String isbn) {
        if (StringUtils.isBlank(isbn)) {
            return "";
        }
        return isbn.replaceAll("[^0-9Xx]", "").toUpperCase();
    }

    /**
     * Determines the type of ISBN.
     * 
     * @param isbn the ISBN to check
     * @return "ISBN-10", "ISBN-13", or "INVALID"
     */
    public static String getIsbnType(String isbn) {
        if (StringUtils.isBlank(isbn)) {
            return "INVALID";
        }
        
        String cleanIsbn = cleanIsbn(isbn);
        
        if (cleanIsbn.length() == 10 && isValidIsbn10(cleanIsbn)) {
            return "ISBN-10";
        } else if (cleanIsbn.length() == 13 && isValidIsbn13(cleanIsbn)) {
            return "ISBN-13";
        }
        
        return "INVALID";
    }

    /**
     * Extracts the check digit from an ISBN.
     * 
     * @param isbn the ISBN
     * @return the check digit character, or null if invalid
     */
    public static Character getCheckDigit(String isbn) {
        if (StringUtils.isBlank(isbn)) {
            return null;
        }
        
        String cleanIsbn = cleanIsbn(isbn);
        
        if (cleanIsbn.length() != 10 && cleanIsbn.length() != 13) {
            return null;
        }
        
        return cleanIsbn.charAt(cleanIsbn.length() - 1);
    }

    /**
     * Validates and returns the normalized ISBN, or null if invalid.
     * 
     * @param isbn the ISBN to validate and normalize
     * @return normalized ISBN (cleaned and validated), or null if invalid
     */
    public static String validateAndNormalize(String isbn) {
        if (!isValid(isbn)) {
            return null;
        }
        return cleanIsbn(isbn);
    }
}
