package com.library.entity;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing a book in the library system.
 * 
 * A book has relationships with:
 * - Authors (many-to-many through BookAuthor join table)
 * - Category (many-to-one)
 * - Publisher (many-to-one)
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "books", indexes = {
        @Index(name = "idx_book_isbn", columnList = "isbn", unique = true),
        @Index(name = "idx_book_title", columnList = "title"),
        @Index(name = "idx_book_category", columnList = "category_id"),
        @Index(name = "idx_book_publisher", columnList = "publisher_id"),
        @Index(name = "idx_book_publication_date", columnList = "publication_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * The ISBN (International Standard Book Number) of the book.
     * Must be unique across all books in the system.
     */
    @NotBlank(message = "ISBN is required")
    @Size(min = 10, max = 17, message = "ISBN must be between 10 and 17 characters")
    @Column(name = "isbn", nullable = false, unique = true, length = 17)
    private String isbn;

    /**
     * The title of the book.
     */
    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 500, message = "Title must be between 1 and 500 characters")
    @Column(name = "title", nullable = false, length = 500)
    private String title;

    /**
     * Optional subtitle of the book.
     */
    @Size(max = 500, message = "Subtitle cannot exceed 500 characters")
    @Column(name = "subtitle", length = 500)
    private String subtitle;

    /**
     * Brief description or synopsis of the book.
     */
    @Size(max = 4000, message = "Description cannot exceed 4000 characters")
    @Column(name = "description", length = 4000)
    private String description;

    /**
     * The language the book is written in.
     */
    @NotBlank(message = "Language is required")
    @Size(max = 50, message = "Language cannot exceed 50 characters")
    @Column(name = "language", nullable = false, length = 50)
    @Builder.Default
    private String language = "English";

    /**
     * Number of pages in the book.
     */
    @Min(value = 1, message = "Page count must be at least 1")
    @Max(value = 50000, message = "Page count cannot exceed 50000")
    @Column(name = "page_count")
    private Integer pageCount;

    /**
     * The date when the book was published.
     */
    @Column(name = "publication_date")
    private LocalDate publicationDate;

    /**
     * Edition number of the book.
     */
    @Size(max = 50, message = "Edition cannot exceed 50 characters")
    @Column(name = "edition", length = 50)
    private String edition;

    /**
     * Cover image URL or path.
     */
    @Size(max = 1000, message = "Cover image URL cannot exceed 1000 characters")
    @Column(name = "cover_image_url", length = 1000)
    private String coverImageUrl;

    /**
     * Standard price of the book.
     */
    @DecimalMin(value = "0.00", message = "Price cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Price must have at most 8 integer digits and 2 decimal places")
    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    /**
     * Total number of copies owned by the library.
     */
    @Min(value = 0, message = "Total copies cannot be negative")
    @Column(name = "total_copies", nullable = false)
    @Builder.Default
    private Integer totalCopies = 1;

    /**
     * Number of copies currently available for borrowing.
     */
    @Min(value = 0, message = "Available copies cannot be negative")
    @Column(name = "available_copies", nullable = false)
    @Builder.Default
    private Integer availableCopies = 1;

    /**
     * Location of the book in the library (e.g., shelf number, aisle).
     */
    @Size(max = 100, message = "Location cannot exceed 100 characters")
    @Column(name = "location", length = 100)
    private String location;

    /**
     * Format of the book (e.g., Hardcover, Paperback, eBook).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "book_format", length = 20)
    @Builder.Default
    private BookFormat bookFormat = BookFormat.PAPERBACK;

    /**
     * Current status of the book.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private BookStatus status = BookStatus.AVAILABLE;

    /**
     * The category this book belongs to.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    /**
     * The publisher of this book.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publisher_id")
    private Publisher publisher;

    /**
     * The authors of this book (many-to-many relationship).
     */
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<BookAuthor> bookAuthors = new HashSet<>();

    /**
     * Adds an author to this book with an optional role.
     * 
     * @param author the author to add
     * @param role the author's role (e.g., PRIMARY_AUTHOR, CO_AUTHOR)
     */
    public void addAuthor(Author author, AuthorRole role) {
        BookAuthor bookAuthor = new BookAuthor();
        bookAuthor.setBook(this);
        bookAuthor.setAuthor(author);
        bookAuthor.setRole(role != null ? role : AuthorRole.PRIMARY_AUTHOR);
        bookAuthors.add(bookAuthor);
    }

    /**
     * Removes an author from this book.
     * 
     * @param author the author to remove
     */
    public void removeAuthor(Author author) {
        bookAuthors.removeIf(ba -> ba.getAuthor().equals(author));
    }

    /**
     * Checks if the book is currently available for borrowing.
     * 
     * @return true if at least one copy is available
     */
    public boolean isAvailable() {
        return availableCopies > 0 && status == BookStatus.AVAILABLE;
    }

    /**
     * Decrements the available copies when a book is borrowed.
     * 
     * @throws IllegalStateException if no copies are available
     */
    public void borrow() {
        if (availableCopies <= 0) {
            throw new IllegalStateException("No copies available for borrowing");
        }
        availableCopies--;
        if (availableCopies == 0) {
            status = BookStatus.BORROWED;
        }
    }

    /**
     * Increments the available copies when a book is returned.
     */
    public void returnBook() {
        availableCopies++;
        if (availableCopies > 0 && status == BookStatus.BORROWED) {
            status = BookStatus.AVAILABLE;
        }
    }

    /**
     * Book format enumeration.
     */
    public enum BookFormat {
        HARDCOVER,
        PAPERBACK,
        EBOOK,
        AUDIOBOOK,
        MAGAZINE,
        JOURNAL
    }

    /**
     * Book status enumeration.
     */
    public enum BookStatus {
        AVAILABLE,
        BORROWED,
        RESERVED,
        MAINTENANCE,
        LOST,
        DAMAGED,
        ARCHIVED
    }

    /**
     * Author role enumeration for book-author relationship.
     */
    public enum AuthorRole {
        PRIMARY_AUTHOR,
        CO_AUTHOR,
        EDITOR,
        TRANSLATOR,
        ILLUSTRATOR,
        CONTRIBUTOR
    }
}
// Fix: Update book status on borrow
