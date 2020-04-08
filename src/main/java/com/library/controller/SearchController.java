package com.library.controller;

import com.library.dto.BookDTO;
import com.library.service.SearchService;
import com.library.util.PageableUtils;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for search operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/search")
@Api(tags = "Search")
public class SearchController {

    private static final Logger logger = LoggerFactory.getLogger(SearchController.class);

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/books")
    @ApiOperation(value = "Search books by keyword")
    public ResponseEntity<Page<BookDTO>> searchBooks(
            @ApiParam(value = "Search keyword", required = true) @RequestParam String q,
            Pageable pageable) {
        logger.debug("Searching books with keyword: {}", q);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<BookDTO> results = searchService.searchBooks(q, validatedPageable);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/books/advanced")
    @ApiOperation(value = "Advanced book search with filters")
    public ResponseEntity<Page<BookDTO>> searchBooksAdvanced(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) Long publisherId,
            @RequestParam(required = false) Integer yearFrom,
            @RequestParam(required = false) Integer yearTo,
            @RequestParam(required = false) Boolean available,
            Pageable pageable) {
        
        logger.debug("Advanced search: keyword={}", keyword);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        
        Page<BookDTO> results = searchService.searchBooksAdvanced(
                keyword, categoryId, authorId, publisherId, yearFrom, yearTo, available, validatedPageable
        );
        
        return ResponseEntity.ok(results);
    }

    @GetMapping("/suggestions")
    @ApiOperation(value = "Get search suggestions")
    public ResponseEntity<List<String>> getSuggestions(
            @ApiParam(value = "Search prefix", required = true) @RequestParam String prefix,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<String> suggestions = searchService.getBookSuggestions(prefix, limit);
        return ResponseEntity.ok(suggestions);
    }

    @GetMapping("/popular")
    @ApiOperation(value = "Get popular search terms")
    public ResponseEntity<List<String>> getPopularSearchTerms(
            @RequestParam(defaultValue = "10") int limit) {
        
        List<String> terms = searchService.getPopularSearchTerms(limit);
        return ResponseEntity.ok(terms);
    }

    @GetMapping("/global")
    @ApiOperation(value = "Global search across all entities")
    public ResponseEntity<Map<String, Object>> globalSearch(
            @ApiParam(value = "Search query", required = true) @RequestParam String q,
            Pageable pageable) {
        
        logger.debug("Global search: {}", q);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        
        SearchService.GlobalSearchResult result = searchService.globalSearch(q, validatedPageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("books", result.getBooks());
        response.put("totalResults", result.getTotalResults());
        
        return ResponseEntity.ok(response);
    }
}
// Improvement: Add rate limiting
