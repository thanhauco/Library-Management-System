package com.library.service;

import com.library.dto.BookRatingDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service for book ratings and reviews.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface RatingService {

    /**
     * Adds or updates a rating for a book.
     */
    BookRatingDTO rateBook(Long userId, Long bookId, Integer rating, String review, String reviewTitle);

    /**
     * Gets ratings for a book.
     */
    Page<BookRatingDTO> getBookRatings(Long bookId, Pageable pageable);

    /**
     * Gets ratings by a user.
     */
    Page<BookRatingDTO> getUserRatings(Long userId, Pageable pageable);

    /**
     * Gets average rating for a book.
     */
    Double getAverageRating(Long bookId);

    /**
     * Marks a review as helpful.
     */
    void markHelpful(Long ratingId);

    /**
     * Deletes a rating.
     */
    void deleteRating(Long ratingId, Long userId);
}
