package com.library.service;

import com.library.dto.PaymentRequestDTO;
import com.library.dto.PaymentResponseDTO;
import com.library.entity.PaymentTransaction;

public interface PaymentService {
    PaymentResponseDTO processPayment(PaymentRequestDTO request);

    PaymentTransaction getTransactionByFineId(Long fineId);

    void refundPayment(String transactionId);
}
