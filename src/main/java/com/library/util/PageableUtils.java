package com.library.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

/**
 * Utility class for pagination operations.
 * 
 * Provides helper methods for validating and creating Pageable objects,
 * as well as generating pagination headers for API responses.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Component
public class PageableUtils {

    private static int defaultPageSize = 20;
    private static int maxPageSize = 100;

    /**
     * Constructor for Spring injection of configuration values.
     * 
     * @param defaultSize the default page size from configuration
     * @param maxSize the maximum page size from configuration
     */
    public PageableUtils(
            @Value("${library.pagination.default-page-size:20}") int defaultSize,
            @Value("${library.pagination.max-page-size:100}") int maxSize) {
        PageableUtils.defaultPageSize = defaultSize;
        PageableUtils.maxPageSize = maxSize;
    }

    /**
     * Validates and adjusts a Pageable to ensure it's within configured limits.
     * 
     * @param pageable the original Pageable
     * @return a validated Pageable with adjusted values if necessary
     */
    public static Pageable validatePageable(Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            return PageRequest.of(0, defaultPageSize);
        }

        int page = Math.max(0, pageable.getPageNumber());
        int size = pageable.getPageSize();

        // Ensure size is within bounds
        if (size <= 0) {
            size = defaultPageSize;
        } else if (size > maxPageSize) {
            size = maxPageSize;
        }

        Sort sort = pageable.getSort();
        if (sort.isSorted()) {
            return PageRequest.of(page, size, sort);
        }

        return PageRequest.of(page, size);
    }

    /**
     * Creates a Pageable with default sorting.
     * 
     * @param page the page number (0-based)
     * @param size the page size
     * @param sortField the field to sort by
     * @param ascending true for ascending, false for descending
     * @return configured Pageable
     */
    public static Pageable createPageable(int page, int size, String sortField, boolean ascending) {
        page = Math.max(0, page);
        size = Math.min(Math.max(1, size), maxPageSize);
        
        Sort sort = ascending ? Sort.by(sortField).ascending() : Sort.by(sortField).descending();
        return PageRequest.of(page, size, sort);
    }

    /**
     * Creates a Pageable with default values.
     * 
     * @return default Pageable (page 0, default size, no sorting)
     */
    public static Pageable createDefaultPageable() {
        return PageRequest.of(0, defaultPageSize);
    }

    /**
     * Creates a Pageable with specified size and default sorting.
     * 
     * @param size the page size
     * @return Pageable with specified size
     */
    public static Pageable createPageableWithSize(int size) {
        size = Math.min(Math.max(1, size), maxPageSize);
        return PageRequest.of(0, size);
    }

    /**
     * Creates a Pageable for fetching the first N items.
     * 
     * @param n the number of items to fetch
     * @return Pageable configured for first N items
     */
    public static Pageable firstN(int n) {
        n = Math.min(Math.max(1, n), maxPageSize);
        return PageRequest.of(0, n);
    }

    /**
     * Creates a Pageable sorted by creation date descending (most recent first).
     * 
     * @param page the page number
     * @param size the page size
     * @return Pageable sorted by createdAt descending
     */
    public static Pageable sortedByCreatedAtDesc(int page, int size) {
        return createPageable(page, size, "createdAt", false);
    }

    /**
     * Creates a Pageable sorted by a field.
     * 
     * @param page the page number
     * @param size the page size
     * @param sortBy the field to sort by
     * @param direction the sort direction ("asc" or "desc")
     * @return configured Pageable
     */
    public static Pageable sortedBy(int page, int size, String sortBy, String direction) {
        boolean ascending = !"desc".equalsIgnoreCase(direction);
        return createPageable(page, size, sortBy, ascending);
    }

    /**
     * Calculates the offset for a given page.
     * 
     * @param pageable the Pageable
     * @return the offset (starting index)
     */
    public static long calculateOffset(Pageable pageable) {
        return (long) pageable.getPageNumber() * pageable.getPageSize();
    }

    /**
     * Calculates the total number of pages.
     * 
     * @param totalElements the total number of elements
     * @param pageSize the page size
     * @return the total number of pages
     */
    public static int calculateTotalPages(long totalElements, int pageSize) {
        if (pageSize <= 0) {
            return 0;
        }
        return (int) Math.ceil((double) totalElements / pageSize);
    }

    /**
     * Checks if there is a next page.
     * 
     * @param currentPage the current page number (0-based)
     * @param totalPages the total number of pages
     * @return true if there is a next page
     */
    public static boolean hasNextPage(int currentPage, int totalPages) {
        return currentPage < totalPages - 1;
    }

    /**
     * Checks if there is a previous page.
     * 
     * @param currentPage the current page number (0-based)
     * @return true if there is a previous page
     */
    public static boolean hasPreviousPage(int currentPage) {
        return currentPage > 0;
    }

    /**
     * Gets the default page size.
     * 
     * @return the default page size
     */
    public static int getDefaultPageSize() {
        return defaultPageSize;
    }

    /**
     * Gets the maximum page size.
     * 
     * @return the maximum page size
     */
    public static int getMaxPageSize() {
        return maxPageSize;
    }
}
