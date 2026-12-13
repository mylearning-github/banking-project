package com.banking.payment_service.dto.internal;

import java.math.BigDecimal;

public record BalanceOperationResponse(
        String operationReference,
        boolean successful,
        BalanceOperationStatus status,
        BigDecimal currentBalance,
        String failureReason
) {
}
