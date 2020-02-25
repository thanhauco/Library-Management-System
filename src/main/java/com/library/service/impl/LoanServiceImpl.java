package com.library.service.impl;

import com.library.dto.LoanCreateDTO;
import com.library.dto.LoanDTO;
import com.library.entity.Book;
import com.library.entity.Loan;
import com.library.entity.User;
import com.library.exception.BadRequestException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.LoanMapper;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.UserRepository;
import com.library.service.LoanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of LoanService for book borrowing operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional
public class LoanServiceImpl implements LoanService {

    private static final Logger logger = LoggerFactory.getLogger(LoanServiceImpl.class);

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final LoanMapper loanMapper;

    @Value("${library.book.max-borrow-days:14}")
    private int maxBorrowDays;

    @Value("${library.book.max-renewals:2}")
    private int maxRenewals;

    @Value("${library.book.fine-per-day:0.50}")
    private BigDecimal finePerDay;

    public LoanServiceImpl(LoanRepository loanRepository,
                          BookRepository bookRepository,
                          UserRepository userRepository,
                          LoanMapper loanMapper) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.loanMapper = loanMapper;
    }

    @Override
    public LoanDTO borrowBook(LoanCreateDTO createDTO) {
        logger.info("Processing book borrow: user={}, book={}", createDTO.getUserId(), createDTO.getBookId());

        User user = userRepository.findById(createDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", createDTO.getUserId()));

        Book book = bookRepository.findById(createDTO.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", createDTO.getBookId()));

        // Validate user can borrow
        if (!canUserBorrowMore(user.getId())) {
            throw new BadRequestException("User has reached maximum borrowable books limit");
        }

        // Check for outstanding fines
        BigDecimal outstandingFines = getTotalUnpaidFinesForUser(user.getId());
        if (outstandingFines != null && outstandingFines.compareTo(BigDecimal.valueOf(10)) > 0) {
            throw new BadRequestException("User has outstanding fines exceeding $10. Please pay fines first.");
        }

        // Check book availability
        if (!isBookAvailable(book.getId())) {
            throw new BadRequestException("Book is not available for borrowing");
        }

        // Check if user already has this book
        Optional<Loan> existingLoan = loanRepository.findActiveLoanForUserAndBook(user.getId(), book.getId());
        if (existingLoan.isPresent()) {
            throw new BadRequestException("User already has this book on loan");
        }

        LocalDate borrowDate = createDTO.getBorrowDate() != null ? createDTO.getBorrowDate() : LocalDate.now();
        LocalDate dueDate = createDTO.getDueDate() != null ? createDTO.getDueDate() : borrowDate.plusDays(maxBorrowDays);

        Loan loan = Loan.builder()
                .user(user)
                .book(book)
                .borrowDate(borrowDate)
                .dueDate(dueDate)
                .status(Loan.LoanStatus.ACTIVE)
                .maxRenewals(maxRenewals)
                .notes(createDTO.getNotes())
                .build();

        // Update book availability
        book.borrow();
        bookRepository.save(book);

        Loan savedLoan = loanRepository.save(loan);
        logger.info("Book borrowed successfully: loanId={}", savedLoan.getId());

        return loanMapper.toDTO(savedLoan);
    }

    @Override
    public LoanDTO returnBook(Long loanId) {
        logger.info("Processing book return: loanId={}", loanId);

        Loan loan = loanRepository.findByIdWithDetails(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "id", loanId));

        if (loan.getReturnDate() != null) {
            throw new BadRequestException("Book has already been returned");
        }

        loan.markReturned(null); // TODO: Pass current user as returnedTo
        
        // Calculate fine if overdue
        if (loan.getReturnDate().isAfter(loan.getDueDate())) {
            loan.calculateFine(finePerDay);
        }

        // Update book availability
        Book book = loan.getBook();
        book.returnBook();
        bookRepository.save(book);

        Loan savedLoan = loanRepository.save(loan);
        logger.info("Book returned successfully: loanId={}", loanId);

        return loanMapper.toDTO(savedLoan);
    }

    @Override
    public LoanDTO renewLoan(Long loanId) {
        logger.info("Processing loan renewal: loanId={}", loanId);

        Loan loan = loanRepository.findByIdWithDetails(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "id", loanId));

        if (!loan.canRenew()) {
            if (loan.isOverdue()) {
                throw new BadRequestException("Cannot renew overdue loan. Please return the book.");
            }
            throw new BadRequestException("Maximum renewals reached for this loan");
        }

        boolean renewed = loan.renew(maxBorrowDays);
        if (!renewed) {
            throw new BadRequestException("Failed to renew loan");
        }

        Loan savedLoan = loanRepository.save(loan);
        logger.info("Loan renewed successfully: loanId={}, newDueDate={}", loanId, savedLoan.getDueDate());

        return loanMapper.toDTO(savedLoan);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LoanDTO> getLoanById(Long id) {
        return loanRepository.findByIdWithDetails(id)
                .map(loanMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoanDTO> getAllLoans(Pageable pageable) {
        return loanRepository.findAll(pageable)
                .map(loanMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoanDTO> getLoansByUser(Long userId, Pageable pageable) {
        return loanRepository.findByUserId(userId, pageable)
                .map(loanMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDTO> getActiveLoansForUser(Long userId) {
        return loanRepository.findActiveLoansForUser(userId).stream()
                .map(loanMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoanDTO> getLoanHistoryForUser(Long userId, Pageable pageable) {
        return loanRepository.findLoanHistoryByUser(userId, pageable)
                .map(loanMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveLoansForUser(Long userId) {
        return loanRepository.countActiveLoansByUser(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canUserBorrowMore(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        long currentLoans = countActiveLoansForUser(userId);
        int maxBooks = user.getMaxBorrowableBooks() != null ? user.getMaxBorrowableBooks() : 5;
        
        return currentLoans < maxBooks;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoanDTO> getLoansByBook(Long bookId, Pageable pageable) {
        return loanRepository.findByBookId(bookId, pageable)
                .map(loanMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDTO> getActiveLoansForBook(Long bookId) {
        return loanRepository.findActiveLoansForBook(bookId).stream()
                .map(loanMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isBookAvailable(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", bookId));
        return book.isAvailable();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoanDTO> getOverdueLoans(Pageable pageable) {
        return loanRepository.findOverdueLoans(LocalDate.now(), pageable)
                .map(loanMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDTO> getOverdueLoansForUser(Long userId) {
        return loanRepository.findOverdueLoansByUser(userId, LocalDate.now()).stream()
                .map(loanMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public int markOverdueLoans() {
        return loanRepository.markOverdueLoans(LocalDate.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDTO> getLoansDueSoon(int daysAhead) {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(daysAhead);
        return loanRepository.findLoansDueSoon(today, endDate).stream()
                .map(loanMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void calculateFineForLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "id", loanId));
        
        loan.calculateFine(finePerDay);
        loanRepository.save(loan);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalUnpaidFinesForUser(Long userId) {
        BigDecimal total = loanRepository.getTotalUnpaidFinesByUser(userId);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public long countLoansSince(LocalDate since) {
        return loanRepository.countLoansSince(since);
    }

    @Override
    @Transactional(readOnly = true)
    public long countReturnsSince(LocalDate since) {
        return loanRepository.countReturnsSince(since);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoanDTO> getLoansByDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return loanRepository.findByBorrowDateRange(startDate, endDate, pageable)
                .map(loanMapper::toDTO);
    }
}
// Fix: Check book availability before loan
// Refactor: Extract common logic
