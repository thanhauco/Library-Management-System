package com.library.controller;

import com.library.dto.PaymentRequestDTO;
import com.library.dto.PaymentResponseDTO;
import com.library.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/charge")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<PaymentResponseDTO> chargeCard(@Valid @RequestBody PaymentRequestDTO request) {
        return ResponseEntity.ok(paymentService.processPayment(request));
    }
}
