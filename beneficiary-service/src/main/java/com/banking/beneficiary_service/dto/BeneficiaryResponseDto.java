package com.banking.beneficiary_service.dto;

import com.banking.beneficiary_service.enums.AccountType;
import com.banking.beneficiary_service.enums.BeneficiaryStatus;

import java.time.LocalDateTime;

public record BeneficiaryResponseDto(
        Long id,
        String beneficiaryReference,
        Long customerId,
        String beneficiaryName,
        String accountNumber,
        String bankName,
        String ifscCode,
        AccountType accountType,
        String nickname,
        BeneficiaryStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
