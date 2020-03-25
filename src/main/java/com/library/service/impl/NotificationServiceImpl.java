package com.library.service.impl;

import com.library.repository.LoanRepository;
import com.library.repository.ReservationRepository;
import com.library.repository.UserRepository;
import com.library.service.NotificationService;
import com.library.service.SystemConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Implementation of NotificationService for email notifications.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMMM d, yyyy");

    private final JavaMailSender mailSender;
    private final UserRepository userRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final SystemConfigService configService;

    @Value("${spring.mail.username:noreply@library.com}")
    private String fromEmail;

    @Value("${library.name:Library Management System}")
    private String libraryName;

    @Value("${library.base-url:http://localhost:8080}")
    private String baseUrl;

    public NotificationServiceImpl(JavaMailSender mailSender,
                                   UserRepository userRepository,
                                   LoanRepository loanRepository,
                                   ReservationRepository reservationRepository,
                                   SystemConfigService configService) {
        this.mailSender = mailSender;
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
        this.configService = configService;
    }

    @Override
    public void sendEmail(String to, String subject, String body) {
        if (!isEmailEnabled()) {
            logger.debug("Email notifications disabled, skipping email to: {}", to);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            
            mailSender.send(message);
            logger.info("Email sent to: {}, subject: {}", to, subject);
        } catch (Exception e) {
            logger.error("Failed to send email to: {}", to, e);
        }
    }

    @Override
    @Async
    public void sendEmailAsync(String to, String subject, String body) {
        sendEmail(to, subject, body);
    }

    @Override
    public void sendTemplateEmail(String to, String templateName, Map<String, Object> variables) {
        // In production, use a template engine like Thymeleaf or FreeMarker
        String subject = "Library Notification";
        StringBuilder body = new StringBuilder();
        
        variables.forEach((key, value) -> {
            body.append(key).append(": ").append(value).append("\n");
        });
        
        sendEmail(to, subject, body.toString());
    }

    @Override
    @Async
    public void sendDueDateReminder(Long userId, Long loanId, LocalDate dueDate) {
        userRepository.findById(userId).ifPresent(user -> {
            loanRepository.findById(loanId).ifPresent(loan -> {
                String subject = "[" + libraryName + "] Book Due Reminder";
                String body = String.format(
                        "Dear %s,\n\n" +
                        "This is a reminder that the following book is due on %s:\n\n" +
                        "Title: %s\n" +
                        "ISBN: %s\n\n" +
                        "Please return or renew your book to avoid late fees.\n\n" +
                        "Best regards,\n%s",
                        user.getFirstName(),
                        dueDate.format(DATE_FORMATTER),
                        loan.getBook().getTitle(),
                        loan.getBook().getIsbn(),
                        libraryName
                );
                
                sendEmail(user.getEmail(), subject, body);
            });
        });
    }

    @Override
    @Async
    public void sendOverdueNotification(Long userId, Long loanId, int daysOverdue) {
        userRepository.findById(userId).ifPresent(user -> {
            loanRepository.findById(loanId).ifPresent(loan -> {
                String subject = "[" + libraryName + "] Overdue Book Notice";
                String body = String.format(
                        "Dear %s,\n\n" +
                        "The following book is now %d days overdue:\n\n" +
                        "Title: %s\n" +
                        "ISBN: %s\n" +
                        "Due Date: %s\n\n" +
                        "Late fees are accumulating. Please return this book as soon as possible.\n\n" +
                        "Best regards,\n%s",
                        user.getFirstName(),
                        daysOverdue,
                        loan.getBook().getTitle(),
                        loan.getBook().getIsbn(),
                        loan.getDueDate().format(DATE_FORMATTER),
                        libraryName
                );
                
                sendEmail(user.getEmail(), subject, body);
            });
        });
    }

    @Override
    @Async
    public void sendReservationReadyNotification(Long userId, Long reservationId, LocalDate pickupDeadline) {
        userRepository.findById(userId).ifPresent(user -> {
            reservationRepository.findById(reservationId).ifPresent(reservation -> {
                String subject = "[" + libraryName + "] Your Reserved Book is Ready!";
                String body = String.format(
                        "Dear %s,\n\n" +
                        "Great news! Your reserved book is now available for pickup:\n\n" +
                        "Title: %s\n" +
                        "ISBN: %s\n\n" +
                        "Please pick up your book by %s.\n\n" +
                        "Best regards,\n%s",
                        user.getFirstName(),
                        reservation.getBook().getTitle(),
                        reservation.getBook().getIsbn(),
                        pickupDeadline.format(DATE_FORMATTER),
                        libraryName
                );
                
                sendEmail(user.getEmail(), subject, body);
            });
        });
    }

    @Override
    @Async
    public void sendFineNotification(Long userId, Long fineId, BigDecimal amount) {
        userRepository.findById(userId).ifPresent(user -> {
            String subject = "[" + libraryName + "] Fine Notice";
            String body = String.format(
                    "Dear %s,\n\n" +
                    "A fine of $%.2f has been applied to your account.\n\n" +
                    "Please pay this fine at your earliest convenience.\n\n" +
                    "Best regards,\n%s",
                    user.getFirstName(),
                    amount,
                    libraryName
            );
            
            sendEmail(user.getEmail(), subject, body);
        });
    }

    @Override
    @Async
    public void sendWelcomeEmail(Long userId) {
        userRepository.findById(userId).ifPresent(user -> {
            String subject = "Welcome to " + libraryName + "!";
            String body = String.format(
                    "Dear %s,\n\n" +
                    "Welcome to %s!\n\n" +
                    "Your account has been created successfully.\n" +
                    "Username: %s\n\n" +
                    "You can now:\n" +
                    "- Browse our catalog\n" +
                    "- Borrow books\n" +
                    "- Reserve books\n" +
                    "- Manage your account\n\n" +
                    "Best regards,\n%s",
                    user.getFirstName(),
                    libraryName,
                    user.getUsername(),
                    libraryName
            );
            
            sendEmail(user.getEmail(), subject, body);
        });
    }

    @Override
    @Async
    public void sendPasswordResetEmail(String email, String resetToken) {
        String resetUrl = baseUrl + "/reset-password?token=" + resetToken;
        String subject = "[" + libraryName + "] Password Reset Request";
        String body = String.format(
                "Hello,\n\n" +
                "A password reset has been requested for your account.\n\n" +
                "Click the link below to reset your password:\n%s\n\n" +
                "This link will expire in 24 hours.\n\n" +
                "If you did not request this, please ignore this email.\n\n" +
                "Best regards,\n%s",
                resetUrl,
                libraryName
        );
        
        sendEmail(email, subject, body);
    }

    @Override
    @Async
    public void sendVerificationEmail(String email, String verificationToken) {
        String verifyUrl = baseUrl + "/verify-email?token=" + verificationToken;
        String subject = "[" + libraryName + "] Verify Your Email";
        String body = String.format(
                "Hello,\n\n" +
                "Please verify your email address by clicking the link below:\n%s\n\n" +
                "This link will expire in 24 hours.\n\n" +
                "Best regards,\n%s",
                verifyUrl,
                libraryName
        );
        
        sendEmail(email, subject, body);
    }

    @Override
    public boolean isEmailEnabled() {
        return configService.isEmailNotificationsEnabled();
    }
}
// Improvement: Email templates
// Add: Overdue notification
