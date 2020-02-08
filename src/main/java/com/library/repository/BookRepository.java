package com.library.repository;

import com.library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Book entity operations.
 * 
 * Provides CRUD operations and custom queries for managing books
 * in the library system. Extends JpaSpecificationExecutor for
 * dynamic query building.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    /**
     * Finds a book by its ISBN.
     * 
     * @param isbn the ISBN to search for
     * @return Optional containing the book if found
     */
    Optional<Book> findByIsbn(String isbn);

    /**
     * Checks if a book with the given ISBN exists.
     * 
     * @param isbn the ISBN to check
     * @return true if a book with this ISBN exists
     */
    boolean existsByIsbn(String isbn);

    /**
     * Finds all books with a title containing the given string (case-insensitive).
     * 
     * @param title the title substring to search for
     * @param pageable pagination information
     * @return Page of matching books
     */
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    /**
     * Finds all books in a specific category.
     * 
     * @param categoryId the category ID
     * @param pageable pagination information
     * @return Page of books in the category
     */
    Page<Book> findByCategoryId(Long categoryId, Pageable pageable);

    /**
     * Finds all books from a specific publisher.
     * 
     * @param publisherId the publisher ID
     * @param pageable pagination information
     * @return Page of books from the publisher
     */
    Page<Book> findByPublisherId(Long publisherId, Pageable pageable);

    /**
     * Finds all books with the given status.
     * 
     * @param status the book status
     * @param pageable pagination information
     * @return Page of books with the specified status
     */
    Page<Book> findByStatus(Book.BookStatus status, Pageable pageable);

    /**
     * Finds all available books (status = AVAILABLE and availableCopies > 0).
     * 
     * @param pageable pagination information
     * @return Page of available books
     */
    @Query("SELECT b FROM Book b WHERE b.status = 'AVAILABLE' AND b.availableCopies > 0 AND b.isActive = true")
    Page<Book> findAvailableBooks(Pageable pageable);

    /**
     * Finds books published within a date range.
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @param pageable pagination information
     * @return Page of books published in the date range
     */
    Page<Book> findByPublicationDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);

    /**
     * Finds books by language.
     * 
     * @param language the language to search for
     * @param pageable pagination information
     * @return Page of books in the specified language
     */
    Page<Book> findByLanguageIgnoreCase(String language, Pageable pageable);

    /**
     * Finds books by format.
     * 
     * @param format the book format
     * @param pageable pagination information
     * @return Page of books in the specified format
     */
    Page<Book> findByBookFormat(Book.BookFormat format, Pageable pageable);

    /**
     * Searches books by title, ISBN, or description.
     * 
     * @param keyword the search keyword
     * @param pageable pagination information
     * @return Page of matching books
     */
    @Query("SELECT b FROM Book b WHERE " +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.isbn) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Book> searchBooks(@Param("keyword") String keyword, Pageable pageable);

    /**
     * Finds the most recently added books.
     * 
     * @param pageable pagination information
     * @return Page of recently added books
     */
    @Query("SELECT b FROM Book b WHERE b.isActive = true ORDER BY b.createdAt DESC")
    Page<Book> findRecentlyAdded(Pageable pageable);

    /**
     * Counts books by category.
     * 
     * @param categoryId the category ID
     * @return count of books in the category
     */
    @Query("SELECT COUNT(b) FROM Book b WHERE b.category.id = :categoryId AND b.isActive = true")
    Long countByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * Counts books by publisher.
     * 
     * @param publisherId the publisher ID
     * @return count of books from the publisher
     */
    @Query("SELECT COUNT(b) FROM Book b WHERE b.publisher.id = :publisherId AND b.isActive = true")
    Long countByPublisherId(@Param("publisherId") Long publisherId);

    /**
     * Updates book availability when borrowed.
     * 
     * @param bookId the book ID
     * @return number of updated rows
     */
    @Modifying
    @Query("UPDATE Book b SET b.availableCopies = b.availableCopies - 1 WHERE b.id = :bookId AND b.availableCopies > 0")
    int decrementAvailableCopies(@Param("bookId") Long bookId);

    /**
     * Updates book availability when returned.
     * 
     * @param bookId the book ID
     * @return number of updated rows
     */
    @Modifying
    @Query("UPDATE Book b SET b.availableCopies = b.availableCopies + 1 WHERE b.id = :bookId AND b.availableCopies < b.totalCopies")
    int incrementAvailableCopies(@Param("bookId") Long bookId);

    /**
     * Finds all active books.
     * 
     * @param pageable pagination information
     * @return Page of active books
     */
    Page<Book> findByIsActiveTrue(Pageable pageable);

    /**
     * Finds books by multiple IDs.
     * 
     * @param ids list of book IDs
     * @return list of books matching the IDs
     */
    List<Book> findByIdIn(List<Long> ids);
}
