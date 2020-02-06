package com.library.service;

import com.library.dto.BookDTO;
import com.library.dto.BookCreateDTO;
import com.library.dto.BookUpdateDTO;
import com.library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Book business operations.
 * 
 * Defines the contract for book management including CRUD operations,
 * search functionality, and inventory management.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface BookService {

    /**
     * Creates a new book in the library.
     * 
     * @param createDTO the book creation request
     * @return the created book as DTO
     */
    BookDTO createBook(BookCreateDTO createDTO);

    /**
     * Updates an existing book.
     * 
     * @param id the book ID
     * @param updateDTO the update request
     * @return the updated book as DTO
     */
    BookDTO updateBook(Long id, BookUpdateDTO updateDTO);

    /**
     * Retrieves a book by its ID.
     * 
     * @param id the book ID
     * @return Optional containing the book DTO if found
     */
    Optional<BookDTO> getBookById(Long id);

    /**
     * Retrieves a book by its ISBN.
     * 
     * @param isbn the ISBN
     * @return Optional containing the book DTO if found
     */
    Optional<BookDTO> getBookByIsbn(String isbn);

    /**
     * Retrieves all books with pagination.
     * 
     * @param pageable pagination information
     * @return Page of book DTOs
     */
    Page<BookDTO> getAllBooks(Pageable pageable);

    /**
     * Retrieves all available books.
     * 
     * @param pageable pagination information
     * @return Page of available book DTOs
     */
    Page<BookDTO> getAvailableBooks(Pageable pageable);

    /**
     * Searches books by keyword (title, ISBN, or description).
     * 
     * @param keyword the search term
     * @param pageable pagination information
     * @return Page of matching book DTOs
     */
    Page<BookDTO> searchBooks(String keyword, Pageable pageable);

    /**
     * Retrieves books by category.
     * 
     * @param categoryId the category ID
     * @param pageable pagination information
     * @return Page of book DTOs in the category
     */
    Page<BookDTO> getBooksByCategory(Long categoryId, Pageable pageable);

    /**
     * Retrieves books by publisher.
     * 
     * @param publisherId the publisher ID
     * @param pageable pagination information
     * @return Page of book DTOs from the publisher
     */
    Page<BookDTO> getBooksByPublisher(Long publisherId, Pageable pageable);

    /**
     * Retrieves books by author.
     * 
     * @param authorId the author ID
     * @param pageable pagination information
     * @return Page of book DTOs by the author
     */
    Page<BookDTO> getBooksByAuthor(Long authorId, Pageable pageable);

    /**
     * Retrieves books published within a date range.
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @param pageable pagination information
     * @return Page of book DTOs published in the range
     */
    Page<BookDTO> getBooksByPublicationDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable);

    /**
     * Retrieves recently added books.
     * 
     * @param pageable pagination information
     * @return Page of recently added book DTOs
     */
    Page<BookDTO> getRecentlyAddedBooks(Pageable pageable);

    /**
     * Deletes a book (soft delete).
     * 
     * @param id the book ID
     */
    void deleteBook(Long id);

    /**
     * Restores a soft-deleted book.
     * 
     * @param id the book ID
     * @return the restored book DTO
     */
    BookDTO restoreBook(Long id);

    /**
     * Checks if an ISBN already exists.
     * 
     * @param isbn the ISBN to check
     * @return true if the ISBN exists
     */
    boolean isbnExists(String isbn);

    /**
     * Updates book availability when borrowed.
     * 
     * @param id the book ID
     * @return true if availability was successfully decremented
     */
    boolean borrowBook(Long id);

    /**
     * Updates book availability when returned.
     * 
     * @param id the book ID
     * @return true if availability was successfully incremented
     */
    boolean returnBook(Long id);

    /**
     * Updates the status of a book.
     * 
     * @param id the book ID
     * @param status the new status
     * @return the updated book DTO
     */
    BookDTO updateBookStatus(Long id, Book.BookStatus status);

    /**
     * Adds an author to a book.
     * 
     * @param bookId the book ID
     * @param authorId the author ID
     * @param role the author's role
     * @return the updated book DTO
     */
    BookDTO addAuthorToBook(Long bookId, Long authorId, Book.AuthorRole role);

    /**
     * Removes an author from a book.
     * 
     * @param bookId the book ID
     * @param authorId the author ID
     * @return the updated book DTO
     */
    BookDTO removeAuthorFromBook(Long bookId, Long authorId);

    /**
     * Retrieves multiple books by their IDs.
     * 
     * @param ids list of book IDs
     * @return list of book DTOs
     */
    List<BookDTO> getBooksByIds(List<Long> ids);

    /**
     * Counts total books in the library.
     * 
     * @return total book count
     */
    long countAllBooks();

    /**
     * Counts available books.
     * 
     * @return available book count
     */
    long countAvailableBooks();
}
