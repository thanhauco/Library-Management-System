package com.library.service;

import com.library.dto.BookDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for search operations.
 * 
 * Provides advanced search capabilities across multiple entities.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface SearchService {

    /**
     * Searches books by keyword across multiple fields.
     */
    Page<BookDTO> searchBooks(String keyword, Pageable pageable);

    /**
     * Searches books with filters.
     */
    Page<BookDTO> searchBooksAdvanced(
            String keyword,
            Long categoryId,
            Long authorId,
            Long publisherId,
            Integer yearFrom,
            Integer yearTo,
            Boolean available,
            Pageable pageable
    );

    /**
     * Gets search suggestions for books.
     */
    List<String> getBookSuggestions(String prefix, int limit);

    /**
     * Gets popular search terms.
     */
    List<String> getPopularSearchTerms(int limit);

    /**
     * Logs a search query for analytics.
     */
    void logSearchQuery(String query, int resultCount);

    /**
     * Performs full-text search across all entities.
     */
    GlobalSearchResult globalSearch(String query, Pageable pageable);

    /**
     * Global search result containing results from multiple entities.
     */
    class GlobalSearchResult {
        private Page<BookDTO> books;
        private long totalResults;

        public GlobalSearchResult() {}

        public GlobalSearchResult(Page<BookDTO> books) {
            this.books = books;
            this.totalResults = books != null ? books.getTotalElements() : 0;
        }

        public Page<BookDTO> getBooks() { return books; }
        public void setBooks(Page<BookDTO> books) { this.books = books; }
        public long getTotalResults() { return totalResults; }
        public void setTotalResults(long totalResults) { this.totalResults = totalResults; }
    }
}
