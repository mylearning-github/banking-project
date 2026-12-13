package com.banking.payment_service.dto.internal;

import java.math.BigDecimal;

public record AccountTransferResponse(
        String operationReference,
        String sourceAccountNumber,
        String destinationAccountNumber,
        BigDecimal sourceBalance,
        BigDecimal destinationBalance
) {
}
