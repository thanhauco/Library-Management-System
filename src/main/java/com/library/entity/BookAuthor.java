package com.library.entity;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Join entity for the many-to-many relationship between Book and Author.
 * 
 * This entity allows additional attributes on the relationship, such as
 * the author's role (primary author, co-author, editor, etc.) and the
 * order in which authors should be listed.
 * 
 * Using a join entity instead of a simple @ManyToMany annotation provides:
 * - Additional attributes on the relationship
 * - Better control over the join table schema
 * - Easier querying of relationship data
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "book_authors", indexes = {
        @Index(name = "idx_book_author_book", columnList = "book_id"),
        @Index(name = "idx_book_author_author", columnList = "author_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookAuthor implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Composite primary key for the book-author relationship.
     */
    @EmbeddedId
    private BookAuthorId id = new BookAuthorId();

    /**
     * The book in this relationship.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("bookId")
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    /**
     * The author in this relationship.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("authorId")
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    /**
     * The role of the author for this specific book.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    @NotNull(message = "Author role is required")
    @Builder.Default
    private Book.AuthorRole role = Book.AuthorRole.PRIMARY_AUTHOR;

    /**
     * The order in which authors should be listed for this book.
     * Lower numbers appear first.
     */
    @Min(value = 1, message = "Author order must be at least 1")
    @Column(name = "author_order", nullable = false)
    @Builder.Default
    private Integer authorOrder = 1;

    /**
     * Any additional contribution notes (e.g., "Foreword by", "Introduction by").
     */
    @Column(name = "contribution_notes", length = 500)
    private String contributionNotes;

    /**
     * Convenience constructor for creating a book-author relationship.
     * 
     * @param book the book
     * @param author the author
     * @param role the author's role
     */
    public BookAuthor(Book book, Author author, Book.AuthorRole role) {
        this.book = book;
        this.author = author;
        this.role = role;
        this.id = new BookAuthorId(book.getId(), author.getId());
    }

    /**
     * Sets the book and updates the composite key.
     * 
     * @param book the book to set
     */
    public void setBook(Book book) {
        this.book = book;
        if (book != null) {
            this.id.setBookId(book.getId());
        }
    }

    /**
     * Sets the author and updates the composite key.
     * 
     * @param author the author to set
     */
    public void setAuthor(Author author) {
        this.author = author;
        if (author != null) {
            this.id.setAuthorId(author.getId());
        }
    }

    /**
     * Checks if this author is the primary author of the book.
     * 
     * @return true if this is the primary author
     */
    public boolean isPrimaryAuthor() {
        return role == Book.AuthorRole.PRIMARY_AUTHOR;
    }

    /**
     * Checks if this author is a co-author of the book.
     * 
     * @return true if this is a co-author
     */
    public boolean isCoAuthor() {
        return role == Book.AuthorRole.CO_AUTHOR;
    }

    /**
     * Returns a formatted attribution string for this author-book relationship.
     * 
     * @return attribution string (e.g., "John Smith (Editor)")
     */
    public String getAttribution() {
        String authorName = author != null ? author.getDisplayName() : "Unknown";
        if (role == Book.AuthorRole.PRIMARY_AUTHOR) {
            return authorName;
        }
        String roleName = role.name().replace("_", " ");
        roleName = roleName.substring(0, 1) + roleName.substring(1).toLowerCase();
        return String.format("%s (%s)", authorName, roleName);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BookAuthor that = (BookAuthor) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return String.format("BookAuthor[bookId=%d, authorId=%d, role=%s]",
                id.getBookId(), id.getAuthorId(), role);
    }

    /**
     * Composite primary key class for BookAuthor entity.
     */
    @Embeddable
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class BookAuthorId implements Serializable {

        private static final long serialVersionUID = 1L;

        @Column(name = "book_id")
        private Long bookId;

        @Column(name = "author_id")
        private Long authorId;
    }
}
