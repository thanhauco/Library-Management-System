package com.library.repository;

import com.library.entity.BookRating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for BookRating entity.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface BookRatingRepository extends JpaRepository<BookRating, Long> {

    Page<BookRating> findByBookId(Long bookId, Pageable pageable);

    Page<BookRating> findByUserId(Long userId, Pageable pageable);

    Optional<BookRating> findByUserIdAndBookId(Long userId, Long bookId);

    @Query("SELECT AVG(r.rating) FROM BookRating r WHERE r.book.id = :bookId")
    Double getAverageRatingByBookId(@Param("bookId") Long bookId);

    @Query("SELECT COUNT(r) FROM BookRating r WHERE r.book.id = :bookId")
    Long countByBookId(@Param("bookId") Long bookId);

    Page<BookRating> findByBookIdAndStatus(Long bookId, BookRating.ReviewStatus status, Pageable pageable);

    List<BookRating> findTop10ByBookIdOrderByHelpfulCountDesc(Long bookId);
}
