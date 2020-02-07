package com.library.controller;

import com.library.config.SwaggerConfig;
import com.library.dto.BookCreateDTO;
import com.library.dto.BookDTO;
import com.library.dto.BookUpdateDTO;
import com.library.entity.Book;
import com.library.exception.ResourceNotFoundException;
import com.library.service.BookService;
import com.library.util.PageableUtils;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for Book management endpoints.
 * 
 * Provides CRUD operations and search functionality for books
 * in the library system.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/books")
@Api(tags = SwaggerConfig.TAG_BOOKS)
@Validated
public class BookController {

    private static final Logger logger = LoggerFactory.getLogger(BookController.class);

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    @ApiOperation(value = "Create a new book", notes = "Creates a new book in the library system")
    @ApiResponses({
            @ApiResponse(code = 201, message = "Book created successfully"),
            @ApiResponse(code = 400, message = "Invalid request data"),
            @ApiResponse(code = 409, message = "Book with this ISBN already exists")
    })
    public ResponseEntity<BookDTO> createBook(@Valid @RequestBody BookCreateDTO createDTO) {
        logger.info("REST request to create book: {}", createDTO.getTitle());
        BookDTO createdBook = bookService.createBook(createDTO);
        return new ResponseEntity<>(createdBook, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "Update a book", notes = "Updates an existing book by ID")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Book updated successfully"),
            @ApiResponse(code = 400, message = "Invalid request data"),
            @ApiResponse(code = 404, message = "Book not found"),
            @ApiResponse(code = 409, message = "ISBN conflict with another book")
    })
    public ResponseEntity<BookDTO> updateBook(
            @ApiParam(value = "Book ID", required = true) @PathVariable Long id,
            @Valid @RequestBody BookUpdateDTO updateDTO) {
        logger.info("REST request to update book ID: {}", id);
        BookDTO updatedBook = bookService.updateBook(id, updateDTO);
        return ResponseEntity.ok(updatedBook);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "Get a book by ID", notes = "Retrieves a single book by its ID")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Book found"),
            @ApiResponse(code = 404, message = "Book not found")
    })
    public ResponseEntity<BookDTO> getBookById(
            @ApiParam(value = "Book ID", required = true) @PathVariable Long id) {
        logger.debug("REST request to get book ID: {}", id);
        return bookService.getBookById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));
    }

    @GetMapping("/isbn/{isbn}")
    @ApiOperation(value = "Get a book by ISBN", notes = "Retrieves a single book by its ISBN")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Book found"),
            @ApiResponse(code = 404, message = "Book not found")
    })
    public ResponseEntity<BookDTO> getBookByIsbn(
            @ApiParam(value = "ISBN", required = true) @PathVariable String isbn) {
        logger.debug("REST request to get book by ISBN: {}", isbn);
        return bookService.getBookByIsbn(isbn)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "ISBN", isbn));
    }

    @GetMapping
    @ApiOperation(value = "Get all books", notes = "Retrieves all books with pagination")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "Page number (0-based)", dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "size", value = "Page size", dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "sort", value = "Sort field,direction (e.g., title,asc)", dataType = "string", paramType = "query")
    })
    public ResponseEntity<Page<BookDTO>> getAllBooks(Pageable pageable) {
        logger.debug("REST request to get all books");
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<BookDTO> books = bookService.getAllBooks(validatedPageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/available")
    @ApiOperation(value = "Get available books", notes = "Retrieves all currently available books")
    public ResponseEntity<Page<BookDTO>> getAvailableBooks(Pageable pageable) {
        logger.debug("REST request to get available books");
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<BookDTO> books = bookService.getAvailableBooks(validatedPageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/search")
    @ApiOperation(value = "Search books", notes = "Search books by title, ISBN, or description")
    public ResponseEntity<Page<BookDTO>> searchBooks(
            @ApiParam(value = "Search keyword", required = true) @RequestParam String q,
            Pageable pageable) {
        logger.debug("REST request to search books with keyword: {}", q);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<BookDTO> books = bookService.searchBooks(q, validatedPageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/category/{categoryId}")
    @ApiOperation(value = "Get books by category", notes = "Retrieves all books in a specific category")
    public ResponseEntity<Page<BookDTO>> getBooksByCategory(
            @ApiParam(value = "Category ID", required = true) @PathVariable Long categoryId,
            Pageable pageable) {
        logger.debug("REST request to get books by category ID: {}", categoryId);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<BookDTO> books = bookService.getBooksByCategory(categoryId, validatedPageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/publisher/{publisherId}")
    @ApiOperation(value = "Get books by publisher", notes = "Retrieves all books from a specific publisher")
    public ResponseEntity<Page<BookDTO>> getBooksByPublisher(
            @ApiParam(value = "Publisher ID", required = true) @PathVariable Long publisherId,
            Pageable pageable) {
        logger.debug("REST request to get books by publisher ID: {}", publisherId);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<BookDTO> books = bookService.getBooksByPublisher(publisherId, validatedPageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/author/{authorId}")
    @ApiOperation(value = "Get books by author", notes = "Retrieves all books by a specific author")
    public ResponseEntity<Page<BookDTO>> getBooksByAuthor(
            @ApiParam(value = "Author ID", required = true) @PathVariable Long authorId,
            Pageable pageable) {
        logger.debug("REST request to get books by author ID: {}", authorId);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<BookDTO> books = bookService.getBooksByAuthor(authorId, validatedPageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/published-between")
    @ApiOperation(value = "Get books by publication date range", notes = "Retrieves books published within a date range")
    public ResponseEntity<Page<BookDTO>> getBooksByDateRange(
            @ApiParam(value = "Start date (yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @ApiParam(value = "End date (yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Pageable pageable) {
        logger.debug("REST request to get books published between {} and {}", startDate, endDate);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<BookDTO> books = bookService.getBooksByPublicationDateRange(startDate, endDate, validatedPageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/recent")
    @ApiOperation(value = "Get recently added books", notes = "Retrieves the most recently added books")
    public ResponseEntity<Page<BookDTO>> getRecentBooks(Pageable pageable) {
        logger.debug("REST request to get recently added books");
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<BookDTO> books = bookService.getRecentlyAddedBooks(validatedPageable);
        return ResponseEntity.ok(books);
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "Delete a book", notes = "Soft deletes a book by ID")
    @ApiResponses({
            @ApiResponse(code = 204, message = "Book deleted successfully"),
            @ApiResponse(code = 404, message = "Book not found")
    })
    public ResponseEntity<Void> deleteBook(
            @ApiParam(value = "Book ID", required = true) @PathVariable Long id) {
        logger.info("REST request to delete book ID: {}", id);
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @ApiOperation(value = "Restore a deleted book", notes = "Restores a soft-deleted book")
    public ResponseEntity<BookDTO> restoreBook(
            @ApiParam(value = "Book ID", required = true) @PathVariable Long id) {
        logger.info("REST request to restore book ID: {}", id);
        BookDTO restoredBook = bookService.restoreBook(id);
        return ResponseEntity.ok(restoredBook);
    }

    @PatchMapping("/{id}/status")
    @ApiOperation(value = "Update book status", notes = "Updates the status of a book")
    public ResponseEntity<BookDTO> updateBookStatus(
            @ApiParam(value = "Book ID", required = true) @PathVariable Long id,
            @ApiParam(value = "New status", required = true) @RequestParam Book.BookStatus status) {
        logger.info("REST request to update status of book ID: {} to {}", id, status);
        BookDTO updatedBook = bookService.updateBookStatus(id, status);
        return ResponseEntity.ok(updatedBook);
    }

    @PostMapping("/{bookId}/authors/{authorId}")
    @ApiOperation(value = "Add author to book", notes = "Adds an author to a book with specified role")
    public ResponseEntity<BookDTO> addAuthorToBook(
            @ApiParam(value = "Book ID", required = true) @PathVariable Long bookId,
            @ApiParam(value = "Author ID", required = true) @PathVariable Long authorId,
            @ApiParam(value = "Author's role") @RequestParam(defaultValue = "CO_AUTHOR") Book.AuthorRole role) {
        logger.info("REST request to add author {} to book {} with role {}", authorId, bookId, role);
        BookDTO updatedBook = bookService.addAuthorToBook(bookId, authorId, role);
        return ResponseEntity.ok(updatedBook);
    }

    @DeleteMapping("/{bookId}/authors/{authorId}")
    @ApiOperation(value = "Remove author from book", notes = "Removes an author from a book")
    public ResponseEntity<BookDTO> removeAuthorFromBook(
            @ApiParam(value = "Book ID", required = true) @PathVariable Long bookId,
            @ApiParam(value = "Author ID", required = true) @PathVariable Long authorId) {
        logger.info("REST request to remove author {} from book {}", authorId, bookId);
        BookDTO updatedBook = bookService.removeAuthorFromBook(bookId, authorId);
        return ResponseEntity.ok(updatedBook);
    }

    @PostMapping("/batch")
    @ApiOperation(value = "Get books by IDs", notes = "Retrieves multiple books by their IDs")
    public ResponseEntity<List<BookDTO>> getBooksByIds(@RequestBody List<Long> ids) {
        logger.debug("REST request to get books by IDs: {}", ids);
        List<BookDTO> books = bookService.getBooksByIds(ids);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/check-isbn")
    @ApiOperation(value = "Check ISBN availability", notes = "Checks if an ISBN is already in use")
    public ResponseEntity<Boolean> checkIsbnExists(
            @ApiParam(value = "ISBN to check", required = true) @RequestParam String isbn) {
        boolean exists = bookService.isbnExists(isbn);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/count")
    @ApiOperation(value = "Count books", notes = "Returns the total number of books in the library")
    public ResponseEntity<Long> countBooks() {
        return ResponseEntity.ok(bookService.countAllBooks());
    }

    @GetMapping("/count/available")
    @ApiOperation(value = "Count available books", notes = "Returns the number of available books")
    public ResponseEntity<Long> countAvailableBooks() {
        return ResponseEntity.ok(bookService.countAvailableBooks());
    }
}
// Clean: Remove unused imports
// Fix: Add validation for ISBN
