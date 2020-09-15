package com.library.entity;

import lombok.*;
import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * Entity for book ratings and reviews.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "book_ratings", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "user_id", "book_id" })
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookRating extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false)
    @Min(1)
    @Max(5)
    private Integer rating;

    @Column(length = 2000)
    private String review;

    @Column(name = "review_title", length = 200)
    private String reviewTitle;

    @Column(name = "is_verified_purchase")
    private boolean verifiedPurchase;

    @Column(name = "helpful_count")
    private int helpfulCount;

    @Column(name = "review_date")
    private LocalDateTime reviewDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ReviewStatus status = ReviewStatus.PENDING;

    public enum ReviewStatus {
        PENDING, APPROVED, REJECTED, FLAGGED
    }

    @PrePersist
    protected void onPrePersist() {
        if (reviewDate == null) {
            reviewDate = LocalDateTime.now();
        }
    }
}
