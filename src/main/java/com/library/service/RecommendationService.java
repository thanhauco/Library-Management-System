package com.library.service;

import com.library.dto.BookDTO;
import java.util.List;

/**
 * Service for book recommendations based on user preferences and history.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-06-15
 */
public interface RecommendationService {

    /**
     * Gets personalized book recommendations for a user.
     */
    List<BookDTO> getRecommendationsForUser(Long userId, int limit);

    /**
     * Gets similar books based on a given book.
     */
    List<BookDTO> getSimilarBooks(Long bookId, int limit);

    /**
     * Gets popular books in a category.
     */
    List<BookDTO> getPopularInCategory(Long categoryId, int limit);

    /**
     * Gets trending books based on recent loans.
     */
    List<BookDTO> getTrendingBooks(int limit);

    /**
     * Gets new arrivals.
     */
    List<BookDTO> getNewArrivals(int limit);
}
