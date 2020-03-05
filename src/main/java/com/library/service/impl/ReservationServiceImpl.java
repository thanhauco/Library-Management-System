package com.library.service.impl;

import com.library.dto.ReservationCreateDTO;
import com.library.dto.ReservationDTO;
import com.library.entity.Book;
import com.library.entity.Reservation;
import com.library.entity.User;
import com.library.exception.BadRequestException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.ReservationMapper;
import com.library.repository.BookRepository;
import com.library.repository.ReservationRepository;
import com.library.repository.UserRepository;
import com.library.service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of ReservationService for book reservation operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional
public class ReservationServiceImpl implements ReservationService {

    private static final Logger logger = LoggerFactory.getLogger(ReservationServiceImpl.class);

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final ReservationMapper reservationMapper;

    @Value("${library.reservation.expiry-days:30}")
    private int reservationExpiryDays;

    @Value("${library.reservation.pickup-days:3}")
    private int pickupDays;

    public ReservationServiceImpl(ReservationRepository reservationRepository,
                                  BookRepository bookRepository,
                                  UserRepository userRepository,
                                  ReservationMapper reservationMapper) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.reservationMapper = reservationMapper;
    }

    @Override
    public ReservationDTO createReservation(ReservationCreateDTO createDTO) {
        logger.info("Creating reservation: user={}, book={}", createDTO.getUserId(), createDTO.getBookId());

        User user = userRepository.findById(createDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", createDTO.getUserId()));

        Book book = bookRepository.findById(createDTO.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", createDTO.getBookId()));

        // Check if user already has this book reserved
        if (hasUserReservedBook(user.getId(), book.getId())) {
            throw new BadRequestException("User already has an active reservation for this book");
        }

        // Get queue position
        Integer maxPosition = reservationRepository.getMaxQueuePositionForBook(book.getId());
        int queuePosition = (maxPosition != null ? maxPosition : 0) + 1;

        Reservation reservation = Reservation.builder()
                .user(user)
                .book(book)
                .reservationDate(LocalDateTime.now())
                .expiryDate(LocalDate.now().plusDays(reservationExpiryDays))
                .status(Reservation.ReservationStatus.PENDING)
                .queuePosition(queuePosition)
                .notes(createDTO.getNotes())
                .build();

        Reservation savedReservation = reservationRepository.save(reservation);
        logger.info("Reservation created: id={}, queuePosition={}", savedReservation.getId(), queuePosition);

        return reservationMapper.toDTO(savedReservation);
    }

    @Override
    public ReservationDTO cancelReservation(Long reservationId, boolean byStaff) {
        logger.info("Cancelling reservation: id={}, byStaff={}", reservationId, byStaff);

        Reservation reservation = reservationRepository.findByIdWithDetails(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", reservationId));

        if (!reservation.isActive()) {
            throw new BadRequestException("Reservation is not active and cannot be cancelled");
        }

        int originalPosition = reservation.getQueuePosition() != null ? reservation.getQueuePosition() : 0;
        Long bookId = reservation.getBook().getId();

        reservation.cancel(byStaff);
        Reservation savedReservation = reservationRepository.save(reservation);

        // Update queue positions for remaining reservations
        if (originalPosition > 0) {
            reservationRepository.decrementQueuePositions(bookId, originalPosition);
        }

        logger.info("Reservation cancelled: id={}", reservationId);
        return reservationMapper.toDTO(savedReservation);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReservationDTO> getReservationById(Long id) {
        return reservationRepository.findByIdWithDetails(id)
                .map(reservationMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationDTO> getAllReservations(Pageable pageable) {
        return reservationRepository.findAll(pageable)
                .map(reservationMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationDTO> getReservationsByUser(Long userId, Pageable pageable) {
        return reservationRepository.findByUserId(userId, pageable)
                .map(reservationMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDTO> getActiveReservationsForUser(Long userId) {
        return reservationRepository.findActiveReservationsForUser(userId).stream()
                .map(reservationMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationDTO> getReservationHistoryForUser(Long userId, Pageable pageable) {
        return reservationRepository.findReservationHistoryByUser(userId, pageable)
                .map(reservationMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveReservationsForUser(Long userId) {
        return reservationRepository.countActiveReservationsByUser(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDTO> getActiveReservationsForBook(Long bookId) {
        return reservationRepository.findActiveReservationsByBook(bookId).stream()
                .map(reservationMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public int getQueuePositionForBook(Long bookId) {
        Integer max = reservationRepository.getMaxQueuePositionForBook(bookId);
        return max != null ? max : 0;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasUserReservedBook(Long userId, Long bookId) {
        return reservationRepository.findActiveReservationByUserAndBook(userId, bookId).isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationDTO> getReadyForPickup(Pageable pageable) {
        return reservationRepository.findReadyForPickup(pageable)
                .map(reservationMapper::toDTO);
    }

    @Override
    public ReservationDTO markReadyForPickup(Long reservationId) {
        logger.info("Marking reservation ready for pickup: id={}", reservationId);

        Reservation reservation = reservationRepository.findByIdWithDetails(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", reservationId));

        if (reservation.getStatus() != Reservation.ReservationStatus.PENDING) {
            throw new BadRequestException("Only pending reservations can be marked as ready");
        }

        reservation.markReady(pickupDays);
        Reservation savedReservation = reservationRepository.save(reservation);

        logger.info("Reservation ready for pickup: id={}, deadline={}", reservationId, reservation.getPickupDeadline());
        return reservationMapper.toDTO(savedReservation);
    }

    @Override
    public ReservationDTO fulfillReservation(Long reservationId) {
        logger.info("Fulfilling reservation: id={}", reservationId);

        Reservation reservation = reservationRepository.findByIdWithDetails(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", reservationId));

        reservation.markFulfilled();
        
        // Update queue positions
        Long bookId = reservation.getBook().getId();
        int position = reservation.getQueuePosition() != null ? reservation.getQueuePosition() : 0;
        if (position > 0) {
            reservationRepository.decrementQueuePositions(bookId, position);
        }

        Reservation savedReservation = reservationRepository.save(reservation);
        logger.info("Reservation fulfilled: id={}", reservationId);

        return reservationMapper.toDTO(savedReservation);
    }

    @Override
    public void processNextInQueue(Long bookId) {
        Optional<Reservation> nextReservation = reservationRepository.findNextInQueue(bookId);
        nextReservation.ifPresent(reservation -> {
            markReadyForPickup(reservation.getId());
        });
    }

    @Override
    public void updateQueuePositions(Long bookId) {
        List<Reservation> reservations = reservationRepository.findPendingReservationsByBook(bookId);
        int position = 1;
        for (Reservation reservation : reservations) {
            reservation.setQueuePosition(position++);
            reservationRepository.save(reservation);
        }
    }

    @Override
    public int processExpiredReservations() {
        LocalDate today = LocalDate.now();
        int expiredPending = reservationRepository.markExpiredPendingReservations(today);
        int expiredReady = reservationRepository.markExpiredReadyReservations(today);
        
        int total = expiredPending + expiredReady;
        if (total > 0) {
            logger.info("Processed {} expired reservations", total);
        }
        return total;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDTO> getExpiringReservations(int daysAhead) {
        LocalDate deadline = LocalDate.now().plusDays(daysAhead);
        return reservationRepository.findReservationsForPickupReminder(deadline).stream()
                .map(reservationMapper::toDTO)
                .collect(Collectors.toList());
    }
}
// Fix: Queue position calculation
// Fix: Queue position update
