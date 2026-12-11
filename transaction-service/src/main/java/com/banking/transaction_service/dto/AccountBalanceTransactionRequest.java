package com.banking.transaction_service.dto;

import com.banking.transaction_service.enums.TransactionType;

import java.math.BigDecimal;

public record AccountBalanceTransactionRequest(
        String idempotencyKey,
        TransactionType transactionType,
        BigDecimal amount,
        String currency
) {
}
