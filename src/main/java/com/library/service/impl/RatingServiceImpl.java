package com.library.service.impl;

import com.library.dto.BookRatingDTO;
import com.library.entity.BookRating;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.BookRatingRepository;
import com.library.repository.BookRepository;
import com.library.repository.UserRepository;
import com.library.service.RatingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of RatingService.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional
public class RatingServiceImpl implements RatingService {

    private static final Logger logger = LoggerFactory.getLogger(RatingServiceImpl.class);

    private final BookRatingRepository ratingRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public RatingServiceImpl(BookRatingRepository ratingRepository,
            BookRepository bookRepository,
            UserRepository userRepository) {
        this.ratingRepository = ratingRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    @Override
    public BookRatingDTO rateBook(Long userId, Long bookId, Integer rating, String review, String reviewTitle) {
        logger.info("User {} rating book {} with {}", userId, bookId, rating);

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        var book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", bookId));

        BookRating bookRating = ratingRepository.findByUserIdAndBookId(userId, bookId)
                .orElse(new BookRating());

        bookRating.setUser(user);
        bookRating.setBook(book);
        bookRating.setRating(rating);
        bookRating.setReview(review);
        bookRating.setReviewTitle(reviewTitle);
        bookRating.setStatus(BookRating.ReviewStatus.APPROVED);

        bookRating = ratingRepository.save(bookRating);
        return toDTO(bookRating);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookRatingDTO> getBookRatings(Long bookId, Pageable pageable) {
        return ratingRepository.findByBookId(bookId, pageable).map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookRatingDTO> getUserRatings(Long userId, Pageable pageable) {
        return ratingRepository.findByUserId(userId, pageable).map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAverageRating(Long bookId) {
        return ratingRepository.getAverageRatingByBookId(bookId);
    }

    @Override
    public void markHelpful(Long ratingId) {
        var rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new ResourceNotFoundException("Rating", "id", ratingId));
        rating.setHelpfulCount(rating.getHelpfulCount() + 1);
        ratingRepository.save(rating);
    }

    @Override
    public void deleteRating(Long ratingId, Long userId) {
        var rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new ResourceNotFoundException("Rating", "id", ratingId));
        if (!rating.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Cannot delete another user's rating");
        }
        ratingRepository.delete(rating);
    }

    private BookRatingDTO toDTO(BookRating rating) {
        BookRatingDTO dto = new BookRatingDTO();
        dto.setId(rating.getId());
        dto.setUserId(rating.getUser().getId());
        dto.setUserName(rating.getUser().getFirstName());
        dto.setBookId(rating.getBook().getId());
        dto.setBookTitle(rating.getBook().getTitle());
        dto.setRating(rating.getRating());
        dto.setReview(rating.getReview());
        dto.setReviewTitle(rating.getReviewTitle());
        dto.setVerifiedPurchase(rating.isVerifiedPurchase());
        dto.setHelpfulCount(rating.getHelpfulCount());
        dto.setReviewDate(rating.getReviewDate());
        dto.setStatus(rating.getStatus().name());
        return dto;
    }
}
