package com.library.service.impl;

import com.library.dto.BookCreateDTO;
import com.library.dto.BookDTO;
import com.library.dto.BookUpdateDTO;
import com.library.entity.*;
import com.library.exception.BadRequestException;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.BookMapper;
import com.library.repository.*;
import com.library.service.BookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of the BookService interface.
 * 
 * Provides business logic for book management operations including
 * CRUD, search, and inventory management.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional
public class BookServiceImpl implements BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookServiceImpl.class);

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final PublisherRepository publisherRepository;
    private final BookAuthorRepository bookAuthorRepository;
    private final BookMapper bookMapper;

    public BookServiceImpl(BookRepository bookRepository,
                          AuthorRepository authorRepository,
                          CategoryRepository categoryRepository,
                          PublisherRepository publisherRepository,
                          BookAuthorRepository bookAuthorRepository,
                          BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
        this.publisherRepository = publisherRepository;
        this.bookAuthorRepository = bookAuthorRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    public BookDTO createBook(BookCreateDTO createDTO) {
        logger.info("Creating new book with ISBN: {}", createDTO.getIsbn());
        
        if (bookRepository.existsByIsbn(createDTO.getIsbn())) {
            throw new DuplicateResourceException("Book", "ISBN", createDTO.getIsbn());
        }

        Book book = bookMapper.toEntity(createDTO);

        // Set category if provided
        if (createDTO.getCategoryId() != null) {
            Category category = categoryRepository.findById(createDTO.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", createDTO.getCategoryId()));
            book.setCategory(category);
        }

        // Set publisher if provided
        if (createDTO.getPublisherId() != null) {
            Publisher publisher = publisherRepository.findById(createDTO.getPublisherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Publisher", "id", createDTO.getPublisherId()));
            book.setPublisher(publisher);
        }

        Book savedBook = bookRepository.save(book);

        // Add authors if provided
        if (createDTO.getAuthors() != null && !createDTO.getAuthors().isEmpty()) {
            for (BookCreateDTO.AuthorRoleDTO authorRole : createDTO.getAuthors()) {
                Author author = authorRepository.findById(authorRole.getAuthorId())
                        .orElseThrow(() -> new ResourceNotFoundException("Author", "id", authorRole.getAuthorId()));
                
                BookAuthor bookAuthor = new BookAuthor();
                bookAuthor.setBook(savedBook);
                bookAuthor.setAuthor(author);
                bookAuthor.setRole(authorRole.getRole());
                bookAuthor.setAuthorOrder(authorRole.getOrder());
                bookAuthorRepository.save(bookAuthor);
            }
        }

        logger.info("Book created successfully with ID: {}", savedBook.getId());
        return bookMapper.toDTO(savedBook);
    }

    @Override
    public BookDTO updateBook(Long id, BookUpdateDTO updateDTO) {
        logger.info("Updating book with ID: {}", id);
        
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));

        // Check ISBN uniqueness if being updated
        if (updateDTO.getIsbn() != null && !updateDTO.getIsbn().equals(book.getIsbn())) {
            if (bookRepository.existsByIsbn(updateDTO.getIsbn())) {
                throw new DuplicateResourceException("Book", "ISBN", updateDTO.getIsbn());
            }
        }

        // Validate availability
        if (!updateDTO.isValid()) {
            throw new BadRequestException("Available copies cannot exceed total copies");
        }

        bookMapper.updateEntityFromDTO(updateDTO, book);

        // Update category if provided
        if (updateDTO.getCategoryId() != null) {
            Category category = categoryRepository.findById(updateDTO.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", updateDTO.getCategoryId()));
            book.setCategory(category);
        }

        // Update publisher if provided
        if (updateDTO.getPublisherId() != null) {
            Publisher publisher = publisherRepository.findById(updateDTO.getPublisherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Publisher", "id", updateDTO.getPublisherId()));
            book.setPublisher(publisher);
        }

        // Update authors if provided
        if (updateDTO.getAuthors() != null) {
            bookAuthorRepository.deleteByBookId(id);
            for (BookCreateDTO.AuthorRoleDTO authorRole : updateDTO.getAuthors()) {
                Author author = authorRepository.findById(authorRole.getAuthorId())
                        .orElseThrow(() -> new ResourceNotFoundException("Author", "id", authorRole.getAuthorId()));
                
                BookAuthor bookAuthor = new BookAuthor();
                bookAuthor.setBook(book);
                bookAuthor.setAuthor(author);
                bookAuthor.setRole(authorRole.getRole());
                bookAuthor.setAuthorOrder(authorRole.getOrder());
                bookAuthorRepository.save(bookAuthor);
            }
        }

        Book updatedBook = bookRepository.save(book);
        logger.info("Book updated successfully with ID: {}", id);
        return bookMapper.toDTO(updatedBook);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BookDTO> getBookById(Long id) {
        return bookRepository.findById(id)
                .filter(Book::getIsActive)
                .map(bookMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BookDTO> getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .filter(Book::getIsActive)
                .map(bookMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookDTO> getAllBooks(Pageable pageable) {
        return bookRepository.findByIsActiveTrue(pageable)
                .map(bookMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookDTO> getAvailableBooks(Pageable pageable) {
        return bookRepository.findAvailableBooks(pageable)
                .map(bookMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookDTO> searchBooks(String keyword, Pageable pageable) {
        return bookRepository.searchBooks(keyword, pageable)
                .map(bookMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookDTO> getBooksByCategory(Long categoryId, Pageable pageable) {
        return bookRepository.findByCategoryId(categoryId, pageable)
                .map(bookMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookDTO> getBooksByPublisher(Long publisherId, Pageable pageable) {
        return bookRepository.findByPublisherId(publisherId, pageable)
                .map(bookMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookDTO> getBooksByAuthor(Long authorId, Pageable pageable) {
        List<BookAuthor> bookAuthors = bookAuthorRepository.findByAuthorId(authorId);
        List<Long> bookIds = bookAuthors.stream()
                .map(ba -> ba.getBook().getId())
                .collect(Collectors.toList());
        
        if (bookIds.isEmpty()) {
            return Page.empty(pageable);
        }
        
        List<Book> books = bookRepository.findByIdIn(bookIds);
        return bookRepository.findByIsActiveTrue(pageable)
                .map(bookMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookDTO> getBooksByPublicationDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return bookRepository.findByPublicationDateBetween(startDate, endDate, pageable)
                .map(bookMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookDTO> getRecentlyAddedBooks(Pageable pageable) {
        return bookRepository.findRecentlyAdded(pageable)
                .map(bookMapper::toDTO);
    }

    @Override
    public void deleteBook(Long id) {
        logger.info("Soft deleting book with ID: {}", id);
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));
        book.softDelete();
        bookRepository.save(book);
        logger.info("Book soft deleted successfully with ID: {}", id);
    }

    @Override
    public BookDTO restoreBook(Long id) {
        logger.info("Restoring book with ID: {}", id);
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));
        book.restore();
        Book restoredBook = bookRepository.save(book);
        logger.info("Book restored successfully with ID: {}", id);
        return bookMapper.toDTO(restoredBook);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isbnExists(String isbn) {
        return bookRepository.existsByIsbn(isbn);
    }

    @Override
    public boolean borrowBook(Long id) {
        logger.info("Processing book borrow for ID: {}", id);
        int updated = bookRepository.decrementAvailableCopies(id);
        if (updated > 0) {
            logger.info("Book borrowed successfully with ID: {}", id);
            return true;
        }
        logger.warn("Failed to borrow book with ID: {} - no copies available", id);
        return false;
    }

    @Override
    public boolean returnBook(Long id) {
        logger.info("Processing book return for ID: {}", id);
        int updated = bookRepository.incrementAvailableCopies(id);
        if (updated > 0) {
            logger.info("Book returned successfully with ID: {}", id);
            return true;
        }
        logger.warn("Failed to return book with ID: {}", id);
        return false;
    }

    @Override
    public BookDTO updateBookStatus(Long id, Book.BookStatus status) {
        logger.info("Updating status for book ID: {} to {}", id, status);
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));
        book.setStatus(status);
        Book updatedBook = bookRepository.save(book);
        return bookMapper.toDTO(updatedBook);
    }

    @Override
    public BookDTO addAuthorToBook(Long bookId, Long authorId, Book.AuthorRole role) {
        logger.info("Adding author {} to book {} with role {}", authorId, bookId, role);
        
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", bookId));
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author", "id", authorId));

        if (bookAuthorRepository.existsByBookIdAndAuthorId(bookId, authorId)) {
            throw new DuplicateResourceException("BookAuthor", "book-author", bookId + "-" + authorId);
        }

        BookAuthor bookAuthor = new BookAuthor();
        bookAuthor.setBook(book);
        bookAuthor.setAuthor(author);
        bookAuthor.setRole(role);
        bookAuthor.setAuthorOrder(book.getBookAuthors().size() + 1);
        bookAuthorRepository.save(bookAuthor);

        return bookMapper.toDTO(book);
    }

    @Override
    public BookDTO removeAuthorFromBook(Long bookId, Long authorId) {
        logger.info("Removing author {} from book {}", authorId, bookId);
        
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", bookId));

        BookAuthor bookAuthor = bookAuthorRepository.findByBookIdAndAuthorId(bookId, authorId)
                .orElseThrow(() -> new ResourceNotFoundException("BookAuthor", "book-author", bookId + "-" + authorId));

        bookAuthorRepository.delete(bookAuthor);
        return bookMapper.toDTO(book);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookDTO> getBooksByIds(List<Long> ids) {
        return bookRepository.findByIdIn(ids).stream()
                .filter(Book::getIsActive)
                .map(bookMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public long countAllBooks() {
        return bookRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countAvailableBooks() {
        return bookRepository.findAvailableBooks(Pageable.unpaged()).getTotalElements();
    }
}
// Test: Add integration tests
