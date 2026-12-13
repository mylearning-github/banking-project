package com.banking.payment_service.controller;

import com.banking.payment_service.dto.PaymentRequestDto;
import com.banking.payment_service.dto.PaymentResponseDto;
import com.banking.payment_service.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "Initiate and review account payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/transfer")
    @Operation(summary = "Initiate a fund transfer")
    public ResponseEntity<PaymentResponseDto> create(
            @Valid @RequestBody PaymentRequestDto request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.create(request));
    }

    @GetMapping("/{reference}")
    @Operation(summary = "Get payment by reference")
    public PaymentResponseDto getByReference(@PathVariable String reference) {
        return paymentService.getByReference(reference);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get payment history for a customer")
    public List<PaymentResponseDto> getByCustomerId(
            @PathVariable @Positive Long customerId
    ) {
        return paymentService.getByCustomerId(customerId);
    }

    @GetMapping("/account/{accountNumber}")
    @Operation(summary = "Get payment history for an account")
    public List<PaymentResponseDto> getByAccountNumber(
            @PathVariable
            @Pattern(regexp = "^[0-9]{10}$", message = "Account number must be exactly 10 digits")
            String accountNumber
    ) {
        return paymentService.getByAccountNumber(accountNumber);
    }
}
