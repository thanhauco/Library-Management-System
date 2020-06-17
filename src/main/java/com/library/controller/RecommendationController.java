package com.library.controller;

import com.library.dto.BookDTO;
import com.library.service.RecommendationService;
import io.swagger.annotations.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for book recommendations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-06-15
 */
@RestController
@RequestMapping("/api/v1/recommendations")
@Api(tags = "Recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/user/{userId}")
    @ApiOperation(value = "Get personalized recommendations for a user")
    public ResponseEntity<List<BookDTO>> getForUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(recommendationService.getRecommendationsForUser(userId, limit));
    }

    @GetMapping("/similar/{bookId}")
    @ApiOperation(value = "Get books similar to a given book")
    public ResponseEntity<List<BookDTO>> getSimilar(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(recommendationService.getSimilarBooks(bookId, limit));
    }

    @GetMapping("/category/{categoryId}/popular")
    @ApiOperation(value = "Get popular books in a category")
    public ResponseEntity<List<BookDTO>> getPopularInCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(recommendationService.getPopularInCategory(categoryId, limit));
    }

    @GetMapping("/trending")
    @ApiOperation(value = "Get trending books")
    public ResponseEntity<List<BookDTO>> getTrending(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(recommendationService.getTrendingBooks(limit));
    }

    @GetMapping("/new-arrivals")
    @ApiOperation(value = "Get new book arrivals")
    public ResponseEntity<List<BookDTO>> getNewArrivals(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(recommendationService.getNewArrivals(limit));
    }
}
