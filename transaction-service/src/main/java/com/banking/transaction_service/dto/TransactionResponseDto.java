package com.banking.transaction_service.dto;

import com.banking.transaction_service.enums.TransactionStatus;
import com.banking.transaction_service.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponseDto(
        Long id,
        String transactionReference,
        String idempotencyKey,
        String accountNumber,
        TransactionType transactionType,
        BigDecimal amount,
        String currency,
        TransactionStatus transactionStatus,
        String description,
        String failureReason,
        LocalDateTime createdAt,
        LocalDateTime completedAt
) {
}
