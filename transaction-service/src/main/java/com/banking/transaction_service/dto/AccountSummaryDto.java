package com.banking.transaction_service.dto;

import java.math.BigDecimal;

public record AccountSummaryDto(
        Long id,
        String accountNumber,
        BigDecimal balance,
        String currency,
        String accountStatus
) {
}
