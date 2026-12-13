package com.banking.account.dto;

import java.math.BigDecimal;

public record AccountTransferResponseDto(
        String operationReference,
        String sourceAccountNumber,
        String destinationAccountNumber,
        BigDecimal sourceBalance,
        BigDecimal destinationBalance
) {
}
