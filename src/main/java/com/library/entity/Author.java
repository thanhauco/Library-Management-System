package com.library.entity;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing an author in the library system.
 * 
 * Authors can write multiple books and a book can have multiple authors,
 * creating a many-to-many relationship managed through the BookAuthor
 * join entity.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "authors", indexes = {
        @Index(name = "idx_author_name", columnList = "first_name, last_name"),
        @Index(name = "idx_author_email", columnList = "email", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Author extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * The author's first name.
     */
    @NotBlank(message = "First name is required")
    @Size(min = 1, max = 100, message = "First name must be between 1 and 100 characters")
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    /**
     * The author's last name.
     */
    @NotBlank(message = "Last name is required")
    @Size(min = 1, max = 100, message = "Last name must be between 1 and 100 characters")
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    /**
     * Pen name or pseudonym used by the author.
     */
    @Size(max = 200, message = "Pen name cannot exceed 200 characters")
    @Column(name = "pen_name", length = 200)
    private String penName;

    /**
     * The author's email address.
     */
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    @Column(name = "email", unique = true, length = 255)
    private String email;

    /**
     * Brief biography of the author.
     */
    @Size(max = 4000, message = "Biography cannot exceed 4000 characters")
    @Column(name = "biography", length = 4000)
    private String biography;

    /**
     * The author's date of birth.
     */
    @Past(message = "Birth date must be in the past")
    @Column(name = "birth_date")
    private LocalDate birthDate;

    /**
     * The author's date of death (null if still alive).
     */
    @Column(name = "death_date")
    private LocalDate deathDate;

    /**
     * The author's nationality or country of origin.
     */
    @Size(max = 100, message = "Nationality cannot exceed 100 characters")
    @Column(name = "nationality", length = 100)
    private String nationality;

    /**
     * URL to the author's profile image.
     */
    @Size(max = 1000, message = "Image URL cannot exceed 1000 characters")
    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    /**
     * The author's official website.
     */
    @Size(max = 500, message = "Website URL cannot exceed 500 characters")
    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    /**
     * Twitter/X handle of the author.
     */
    @Size(max = 100, message = "Twitter handle cannot exceed 100 characters")
    @Column(name = "twitter_handle", length = 100)
    private String twitterHandle;

    /**
     * Primary genre or subject area the author writes in.
     */
    @Size(max = 100, message = "Primary genre cannot exceed 100 characters")
    @Column(name = "primary_genre", length = 100)
    private String primaryGenre;

    /**
     * Awards and recognitions received by the author.
     */
    @Size(max = 2000, message = "Awards cannot exceed 2000 characters")
    @Column(name = "awards", length = 2000)
    private String awards;

    /**
     * Books written by this author.
     */
    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<BookAuthor> bookAuthors = new HashSet<>();

    /**
     * Returns the full name of the author.
     * 
     * @return concatenated first and last name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Returns the display name (pen name if available, otherwise full name).
     * 
     * @return the name to display for this author
     */
    public String getDisplayName() {
        if (penName != null && !penName.isBlank()) {
            return penName;
        }
        return getFullName();
    }

    /**
     * Checks if the author is deceased.
     * 
     * @return true if the author has a death date set
     */
    public boolean isDeceased() {
        return deathDate != null;
    }

    /**
     * Calculates the author's age.
     * 
     * @return current age or age at death, or null if birth date is not set
     */
    public Integer getAge() {
        if (birthDate == null) {
            return null;
        }
        LocalDate endDate = deathDate != null ? deathDate : LocalDate.now();
        return endDate.getYear() - birthDate.getYear();
    }

    /**
     * Returns the total number of books by this author.
     * 
     * @return count of books
     */
    public int getBookCount() {
        return bookAuthors.size();
    }

    /**
     * Adds a book to this author's collection.
     * 
     * @param book the book to add
     * @param role the author's role for this book
     */
    public void addBook(Book book, Book.AuthorRole role) {
        BookAuthor bookAuthor = new BookAuthor();
        bookAuthor.setBook(book);
        bookAuthor.setAuthor(this);
        bookAuthor.setRole(role != null ? role : Book.AuthorRole.PRIMARY_AUTHOR);
        bookAuthors.add(bookAuthor);
    }

    @Override
    public String toString() {
        return String.format("Author[id=%d, name='%s']", getId(), getFullName());
    }
}
