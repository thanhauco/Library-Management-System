package com.library.controller;

import com.library.dto.BookRatingDTO;
import com.library.service.RatingService;
import io.swagger.annotations.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

/**
 * REST Controller for book ratings.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/ratings")
@Api(tags = "Ratings")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping("/books/{bookId}")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Rate a book")
    public ResponseEntity<BookRatingDTO> rateBook(
            @PathVariable Long bookId,
            @RequestParam Long userId,
            @RequestParam @Min(1) @Max(5) Integer rating,
            @RequestParam(required = false) String review,
            @RequestParam(required = false) String reviewTitle) {
        return ResponseEntity.ok(ratingService.rateBook(userId, bookId, rating, review, reviewTitle));
    }

    @GetMapping("/books/{bookId}")
    @ApiOperation(value = "Get ratings for a book")
    public ResponseEntity<Page<BookRatingDTO>> getBookRatings(
            @PathVariable Long bookId, Pageable pageable) {
        return ResponseEntity.ok(ratingService.getBookRatings(bookId, pageable));
    }

    @GetMapping("/users/{userId}")
    @ApiOperation(value = "Get ratings by a user")
    public ResponseEntity<Page<BookRatingDTO>> getUserRatings(
            @PathVariable Long userId, Pageable pageable) {
        return ResponseEntity.ok(ratingService.getUserRatings(userId, pageable));
    }

    @GetMapping("/books/{bookId}/average")
    @ApiOperation(value = "Get average rating for a book")
    public ResponseEntity<Double> getAverageRating(@PathVariable Long bookId) {
        return ResponseEntity.ok(ratingService.getAverageRating(bookId));
    }

    @PostMapping("/{ratingId}/helpful")
    @ApiOperation(value = "Mark a rating as helpful")
    public ResponseEntity<Void> markHelpful(@PathVariable Long ratingId) {
        ratingService.markHelpful(ratingId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{ratingId}")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Delete a rating")
    public ResponseEntity<Void> deleteRating(
            @PathVariable Long ratingId,
            @RequestParam Long userId) {
        ratingService.deleteRating(ratingId, userId);
        return ResponseEntity.noContent().build();
    }
}
