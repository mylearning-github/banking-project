package com.banking.payment_service.dto;

import com.banking.payment_service.enums.PaymentMode;
import com.banking.payment_service.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponseDto(
        Long id,
        String paymentReference,
        String idempotencyKey,
        Long customerId,
        String sourceAccountNumber,
        String destinationAccountNumber,
        Long beneficiaryId,
        BigDecimal amount,
        String currency,
        PaymentMode paymentMode,
        PaymentStatus paymentStatus,
        String remarks,
        String failureReason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime completedAt
) {
}
