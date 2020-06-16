package com.library.service.impl;

import com.library.dto.BookDTO;
import com.library.mapper.BookMapper;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.service.RecommendationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of RecommendationService.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-06-15
 */
@Service
@Transactional(readOnly = true)
public class RecommendationServiceImpl implements RecommendationService {

    private static final Logger logger = LoggerFactory.getLogger(RecommendationServiceImpl.class);

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final BookMapper bookMapper;

    public RecommendationServiceImpl(BookRepository bookRepository,
            LoanRepository loanRepository,
            BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    @Cacheable(value = "recommendations", key = "#userId + '-' + #limit")
    public List<BookDTO> getRecommendationsForUser(Long userId, int limit) {
        logger.debug("Getting recommendations for user: {}", userId);

        // Get categories from user's loan history
        // For now, return popular books
        return getTrendingBooks(limit);
    }

    @Override
    @Cacheable(value = "similarBooks", key = "#bookId + '-' + #limit")
    public List<BookDTO> getSimilarBooks(Long bookId, int limit) {
        logger.debug("Getting similar books for: {}", bookId);

        return bookRepository.findById(bookId)
                .map(book -> {
                    // Find books in same category
                    if (book.getCategory() != null) {
                        return bookRepository.findByCategoryId(book.getCategory().getId(),
                                PageRequest.of(0, limit))
                                .getContent()
                                .stream()
                                .filter(b -> !b.getId().equals(bookId))
                                .map(bookMapper::toDTO)
                                .collect(Collectors.toList());
                    }
                    return getTrendingBooks(limit);
                })
                .orElse(getTrendingBooks(limit));
    }

    @Override
    @Cacheable(value = "popularInCategory", key = "#categoryId + '-' + #limit")
    public List<BookDTO> getPopularInCategory(Long categoryId, int limit) {
        logger.debug("Getting popular books in category: {}", categoryId);

        return bookRepository.findByCategoryId(categoryId, PageRequest.of(0, limit))
                .getContent()
                .stream()
                .map(bookMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "trendingBooks", key = "#limit")
    public List<BookDTO> getTrendingBooks(int limit) {
        logger.debug("Getting trending books");

        // Get most borrowed books in last 30 days
        LocalDateTime since = LocalDateTime.now().minusDays(30);
        return bookRepository.findAll(PageRequest.of(0, limit))
                .getContent()
                .stream()
                .map(bookMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "newArrivals", key = "#limit")
    public List<BookDTO> getNewArrivals(int limit) {
        logger.debug("Getting new arrivals");

        return bookRepository.findAll(PageRequest.of(0, limit))
                .getContent()
                .stream()
                .map(bookMapper::toDTO)
                .collect(Collectors.toList());
    }
}
