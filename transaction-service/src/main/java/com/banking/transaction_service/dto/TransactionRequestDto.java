package com.banking.transaction_service.dto;

import com.banking.transaction_service.enums.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TransactionRequestDto(
        @NotBlank
        @Size(max = 100)
        String idempotencyKey,

        @NotBlank
        @Pattern(regexp = "^[0-9]{10}$", message = "Account number must be exactly 10 digits")
        String accountNumber,

        @NotNull
        TransactionType transactionType,

        @NotNull
        @DecimalMin(value = "0.01", message = "Transaction amount must be greater than zero")
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount,

        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be a 3-letter uppercase code")
        String currency,

        @Size(max = 255)
        String description
) {
}
