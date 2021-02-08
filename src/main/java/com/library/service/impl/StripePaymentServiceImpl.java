package com.library.service.impl;

import com.library.dto.PaymentRequestDTO;
import com.library.dto.PaymentResponseDTO;
import com.library.entity.Fine;
import com.library.entity.PaymentTransaction;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.FineRepository;
import com.library.repository.PaymentTransactionRepository;
import com.library.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class StripePaymentServiceImpl implements PaymentService {

    private final PaymentTransactionRepository transactionRepository;
    private final FineRepository fineRepository;

    @Override
    @Transactional
    public PaymentResponseDTO processPayment(PaymentRequestDTO request) {
        log.info("Processing Stripe payment for fine: {}", request.getFineId());

        Fine fine = fineRepository.findById(request.getFineId())
                .orElseThrow(() -> new ResourceNotFoundException("Fine", "id", request.getFineId()));

        // Simulate Stripe API call
        String transactionId = "ch_" + UUID.randomUUID().toString();

        PaymentTransaction transaction = PaymentTransaction.builder()
                .transactionId(transactionId)
                .user(fine.getLoan().getUser())
                .fine(fine)
                .amount(request.getAmount())
                .currency("USD")
                .status(PaymentTransaction.PaymentStatus.COMPLETED)
                .paymentMethod("STRIPE_CARD")
                .createdAt(LocalDateTime.now())
                .build();

        transactionRepository.save(transaction);

        // Update fine status
        fine.setStatus(Fine.FineStatus.PAID);
        fineRepository.save(fine);

        return new PaymentResponseDTO(transactionId, "SUCCESS", "Payment processed successfully");
    }

    @Override
    public PaymentTransaction getTransactionByFineId(Long fineId) {
        return transactionRepository.findByFineId(fineId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "fineId", fineId));
    }

    @Override
    public void refundPayment(String transactionId) {
        log.info("Refunding transaction: {}", transactionId);
        PaymentTransaction transaction = transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "id", transactionId));

        transaction.setStatus(PaymentTransaction.PaymentStatus.REFUNDED);
        transactionRepository.save(transaction);
    }
}
