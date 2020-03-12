package com.library.service.impl;

import com.library.dto.FineDTO;
import com.library.dto.FinePaymentDTO;
import com.library.entity.Fine;
import com.library.entity.Loan;
import com.library.entity.User;
import com.library.exception.BadRequestException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.FineMapper;
import com.library.repository.FineRepository;
import com.library.repository.LoanRepository;
import com.library.repository.UserRepository;
import com.library.service.FineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of FineService for fine management operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional
public class FineServiceImpl implements FineService {

    private static final Logger logger = LoggerFactory.getLogger(FineServiceImpl.class);

    private final FineRepository fineRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final FineMapper fineMapper;

    public FineServiceImpl(FineRepository fineRepository,
                          LoanRepository loanRepository,
                          UserRepository userRepository,
                          FineMapper fineMapper) {
        this.fineRepository = fineRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.fineMapper = fineMapper;
    }

    @Override
    public FineDTO createFine(Long userId, Long loanId, BigDecimal amount, Fine.FineType type, String description) {
        logger.info("Creating fine: user={}, amount={}, type={}", userId, amount, type);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Loan loan = null;
        if (loanId != null) {
            loan = loanRepository.findById(loanId)
                    .orElseThrow(() -> new ResourceNotFoundException("Loan", "id", loanId));
        }

        Fine fine = Fine.builder()
                .user(user)
                .loan(loan)
                .amount(amount)
                .fineType(type)
                .status(Fine.FineStatus.PENDING)
                .description(description)
                .dueDate(LocalDate.now().plusDays(14))
                .build();

        Fine savedFine = fineRepository.save(fine);
        logger.info("Fine created: id={}", savedFine.getId());

        return fineMapper.toDTO(savedFine);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FineDTO> getFineById(Long id) {
        return fineRepository.findByIdWithDetails(id)
                .map(fineMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FineDTO> getAllFines(Pageable pageable) {
        return fineRepository.findAll(pageable)
                .map(fineMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FineDTO> getFinesByStatus(Fine.FineStatus status, Pageable pageable) {
        return fineRepository.findByStatus(status, pageable)
                .map(fineMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FineDTO> getFinesByUser(Long userId, Pageable pageable) {
        return fineRepository.findByUserId(userId, pageable)
                .map(fineMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FineDTO> getUnpaidFinesForUser(Long userId) {
        return fineRepository.findUnpaidFinesByUser(userId).stream()
                .map(fineMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FineDTO> getFineHistoryForUser(Long userId, Pageable pageable) {
        return fineRepository.findFineHistoryByUser(userId, pageable)
                .map(fineMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalOutstandingForUser(Long userId) {
        BigDecimal total = fineRepository.getTotalOutstandingByUser(userId);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasOutstandingFines(Long userId) {
        return getTotalOutstandingForUser(userId).compareTo(BigDecimal.ZERO) > 0;
    }

    @Override
    public FineDTO recordPayment(FinePaymentDTO paymentDTO) {
        logger.info("Recording payment: fineId={}, amount={}", paymentDTO.getFineId(), paymentDTO.getAmount());

        Fine fine = fineRepository.findById(paymentDTO.getFineId())
                .orElseThrow(() -> new ResourceNotFoundException("Fine", "id", paymentDTO.getFineId()));

        if (fine.isFullyPaid()) {
            throw new BadRequestException("Fine is already fully paid");
        }

        BigDecimal outstanding = fine.getOutstandingBalance();
        if (paymentDTO.getAmount().compareTo(outstanding) > 0) {
            throw new BadRequestException("Payment amount exceeds outstanding balance");
        }

        fine.recordPayment(paymentDTO.getAmount(), paymentDTO.getPaymentMethod(), 
                          paymentDTO.getTransactionReference(), null);

        Fine savedFine = fineRepository.save(fine);
        logger.info("Payment recorded: fineId={}, newBalance={}", fine.getId(), fine.getOutstandingBalance());

        return fineMapper.toDTO(savedFine);
    }

    @Override
    public FineDTO recordFullPayment(Long fineId, String paymentMethod, String transactionReference) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new ResourceNotFoundException("Fine", "id", fineId));

        BigDecimal outstanding = fine.getOutstandingBalance();
        fine.recordPayment(outstanding, paymentMethod, transactionReference, null);

        Fine savedFine = fineRepository.save(fine);
        logger.info("Full payment recorded: fineId={}", fineId);

        return fineMapper.toDTO(savedFine);
    }

    @Override
    public FineDTO waiveFine(Long fineId, BigDecimal waiveAmount, String reason) {
        logger.info("Waiving fine: fineId={}, amount={}", fineId, waiveAmount);

        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new ResourceNotFoundException("Fine", "id", fineId));

        if (fine.isFullyPaid()) {
            throw new BadRequestException("Fine is already fully paid/waived");
        }

        fine.waive(waiveAmount, reason, null); // TODO: Pass current user

        Fine savedFine = fineRepository.save(fine);
        logger.info("Fine waived: fineId={}, waivedAmount={}", fineId, waiveAmount);

        return fineMapper.toDTO(savedFine);
    }

    @Override
    public FineDTO waiveFullFine(Long fineId, String reason) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new ResourceNotFoundException("Fine", "id", fineId));

        BigDecimal outstanding = fine.getOutstandingBalance();
        return waiveFine(fineId, outstanding, reason);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FineDTO> getFinesByLoan(Long loanId) {
        return fineRepository.findByLoanId(loanId).stream()
                .map(fineMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public FineDTO createOverdueFine(Long loanId) {
        Loan loan = loanRepository.findByIdWithDetails(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "id", loanId));

        if (!loan.isOverdue() && loan.getReturnDate() == null) {
            throw new BadRequestException("Loan is not overdue");
        }

        // Check if overdue fine already exists
        Optional<Fine> existingFine = fineRepository.findByLoanIdAndFineType(loanId, Fine.FineType.OVERDUE);
        if (existingFine.isPresent()) {
            throw new BadRequestException("Overdue fine already exists for this loan");
        }

        Fine fine = Fine.createOverdueFine(loan.getUser(), loan, loan.getFineAmount());
        Fine savedFine = fineRepository.save(fine);

        logger.info("Overdue fine created: fineId={}, loanId={}, amount={}", 
                   savedFine.getId(), loanId, loan.getFineAmount());

        return fineMapper.toDTO(savedFine);
    }

    @Override
    public FineDTO createLostBookFine(Long loanId, BigDecimal bookValue) {
        Loan loan = loanRepository.findByIdWithDetails(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "id", loanId));

        Fine fine = Fine.createLostBookFine(loan.getUser(), loan, bookValue);
        Fine savedFine = fineRepository.save(fine);

        // Mark loan as lost
        loan.setStatus(Loan.LoanStatus.LOST);
        loanRepository.save(loan);

        logger.info("Lost book fine created: fineId={}, loanId={}, amount={}", 
                   savedFine.getId(), loanId, bookValue);

        return fineMapper.toDTO(savedFine);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalFinesGeneratedSince(LocalDateTime since) {
        BigDecimal total = fineRepository.getTotalFinesGeneratedSince(since);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalFinesCollectedSince(LocalDateTime since) {
        BigDecimal total = fineRepository.getTotalFinesCollectedSince(since);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FineDTO> getOverdueFines(Pageable pageable) {
        return fineRepository.findOverdueFines(LocalDate.now(), pageable)
                .map(fineMapper::toDTO);
    }
}
// Fix: Fine calculation for partial days
// Fix: Fine calculation
