package com.banking.payment_service.dto.internal;

import java.math.BigDecimal;

public record AccountSummaryDto(
        Long id,
        String accountNumber,
        Long customerId,
        BigDecimal balance,
        String currency,
        String accountStatus
) {
}
