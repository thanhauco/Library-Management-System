package com.library.service;

import java.util.Map;
import java.util.Optional;

/**
 * Service interface for external book API integration.
 * 
 * Fetches book metadata from external sources like Open Library or Google Books.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface ExternalBookService {

    /**
     * Fetches book information by ISBN from external API.
     */
    Optional<BookMetadata> fetchByIsbn(String isbn);

    /**
     * Searches books by title from external API.
     */
    java.util.List<BookMetadata> searchByTitle(String title, int limit);

    /**
     * Searches books by author from external API.
     */
    java.util.List<BookMetadata> searchByAuthor(String author, int limit);

    /**
     * Fetches book cover image URL.
     */
    Optional<String> fetchCoverUrl(String isbn);

    /**
     * Book metadata from external API.
     */
    class BookMetadata {
        private String isbn;
        private String isbn13;
        private String title;
        private String subtitle;
        private java.util.List<String> authors;
        private java.util.List<String> publishers;
        private Integer publishYear;
        private Integer pageCount;
        private String description;
        private java.util.List<String> subjects;
        private String coverUrl;
        private String language;

        // Getters and Setters
        public String getIsbn() { return isbn; }
        public void setIsbn(String isbn) { this.isbn = isbn; }
        
        public String getIsbn13() { return isbn13; }
        public void setIsbn13(String isbn13) { this.isbn13 = isbn13; }
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getSubtitle() { return subtitle; }
        public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
        
        public java.util.List<String> getAuthors() { return authors; }
        public void setAuthors(java.util.List<String> authors) { this.authors = authors; }
        
        public java.util.List<String> getPublishers() { return publishers; }
        public void setPublishers(java.util.List<String> publishers) { this.publishers = publishers; }
        
        public Integer getPublishYear() { return publishYear; }
        public void setPublishYear(Integer publishYear) { this.publishYear = publishYear; }
        
        public Integer getPageCount() { return pageCount; }
        public void setPageCount(Integer pageCount) { this.pageCount = pageCount; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public java.util.List<String> getSubjects() { return subjects; }
        public void setSubjects(java.util.List<String> subjects) { this.subjects = subjects; }
        
        public String getCoverUrl() { return coverUrl; }
        public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
        
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }
    }
}
// Fix: Add retry logic
