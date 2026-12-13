package com.banking.payment_service.dto;

import com.banking.payment_service.enums.PaymentMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PaymentRequestDto(
        @Pattern(
                regexp = "^[A-Za-z0-9]{6}$",
                message = "Idempotency key must be exactly 6 alphanumeric characters"
        )
        String idempotencyKey,

        @NotNull
        @Positive
        Long customerId,

        @NotBlank
        @Pattern(regexp = "^[0-9]{10}$", message = "Account number must be exactly 10 digits")
        String sourceAccountNumber,

        @NotBlank
        @Pattern(regexp = "^[0-9]{10}$", message = "Account number must be exactly 10 digits")
        String destinationAccountNumber,

        @Positive
        Long beneficiaryId,

        @NotNull
        @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero")
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount,

        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be a 3-letter uppercase code")
        String currency,

        @NotNull
        PaymentMode paymentMode,

        @Size(max = 255)
        String remarks
) {
}
