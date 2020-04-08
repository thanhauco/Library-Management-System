package com.library.service.impl;

import com.library.dto.BookDTO;
import com.library.mapper.BookMapper;
import com.library.repository.BookRepository;
import com.library.service.SearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Implementation of SearchService for search operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional(readOnly = true)
public class SearchServiceImpl implements SearchService {

    private static final Logger logger = LoggerFactory.getLogger(SearchServiceImpl.class);

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    // Simple in-memory search analytics (use Redis in production)
    private final ConcurrentHashMap<String, AtomicInteger> searchTermCounts = new ConcurrentHashMap<>();

    public SearchServiceImpl(BookRepository bookRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    @Cacheable(value = "bookSearch", key = "#keyword + '-' + #pageable.pageNumber")
    public Page<BookDTO> searchBooks(String keyword, Pageable pageable) {
        logger.debug("Searching books with keyword: {}", keyword);
        
        Page<BookDTO> results = bookRepository.searchByKeyword(keyword, pageable)
                .map(bookMapper::toDTO);
        
        // Log search for analytics
        logSearchQuery(keyword, (int) results.getTotalElements());
        
        return results;
    }

    @Override
    public Page<BookDTO> searchBooksAdvanced(
            String keyword,
            Long categoryId,
            Long authorId,
            Long publisherId,
            Integer yearFrom,
            Integer yearTo,
            Boolean available,
            Pageable pageable) {
        
        logger.debug("Advanced search: keyword={}, category={}, author={}", keyword, categoryId, authorId);
        
        // Build dynamic query based on provided filters
        // For simplicity, delegating to the basic search
        // In production, use a specification or criteria query
        
        if (keyword != null && !keyword.isEmpty()) {
            return searchBooks(keyword, pageable);
        }
        
        if (categoryId != null) {
            return bookRepository.findByCategoryId(categoryId, pageable)
                    .map(bookMapper::toDTO);
        }
        
        return bookRepository.findAll(pageable)
                .map(bookMapper::toDTO);
    }

    @Override
    @Cacheable(value = "bookSuggestions", key = "#prefix")
    public List<String> getBookSuggestions(String prefix, int limit) {
        logger.debug("Getting book suggestions for: {}", prefix);
        
        // Simple implementation - search titles
        return bookRepository.findByTitleContainingIgnoreCase(prefix, 
                        org.springframework.data.domain.PageRequest.of(0, limit))
                .getContent()
                .stream()
                .map(book -> book.getTitle())
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getPopularSearchTerms(int limit) {
        return searchTermCounts.entrySet().stream()
                .sorted((a, b) -> b.getValue().get() - a.getValue().get())
                .limit(limit)
                .map(entry -> entry.getKey())
                .collect(Collectors.toList());
    }

    @Override
    public void logSearchQuery(String query, int resultCount) {
        if (query != null && !query.isBlank()) {
            String normalizedQuery = query.toLowerCase().trim();
            searchTermCounts.computeIfAbsent(normalizedQuery, k -> new AtomicInteger(0))
                    .incrementAndGet();
        }
    }

    @Override
    public GlobalSearchResult globalSearch(String query, Pageable pageable) {
        logger.debug("Global search: {}", query);
        
        Page<BookDTO> books = searchBooks(query, pageable);
        
        GlobalSearchResult result = new GlobalSearchResult();
        result.setBooks(books);
        result.setTotalResults(books.getTotalElements());
        
        return result;
    }
}
// Improvement: Cache search results
