package com.banking.payment_service.dto.internal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TransactionRecordRequest(
        @NotBlank
        @Size(max = 50)
        String paymentReference,

        @NotBlank
        @Size(max = 34)
        String accountNumber,

        @NotNull
        BalanceOperationType transactionType,

        @NotNull
        @DecimalMin(value = "0.01", message = "Transaction amount must be greater than zero")
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount,

        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be a 3-letter uppercase code")
        String currency
) {
}
