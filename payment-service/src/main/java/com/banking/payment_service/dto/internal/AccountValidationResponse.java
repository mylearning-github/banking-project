package com.banking.payment_service.dto.internal;

public record AccountValidationResponse(
        Long accountId,
        String accountNumber,
        boolean exists,
        boolean active,
        Long customerId,
        String currency,
        String accountStatus
) {
}
