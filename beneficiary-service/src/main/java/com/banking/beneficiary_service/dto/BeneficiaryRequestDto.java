package com.banking.beneficiary_service.dto;

import com.banking.beneficiary_service.enums.AccountType;
import com.banking.beneficiary_service.enums.BeneficiaryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BeneficiaryRequestDto(
        @NotNull
        @Positive
        Long customerId,

        @NotBlank
        @Size(max = 100)
        String beneficiaryName,

        @NotBlank
        @Size(max = 34)
        String accountNumber,

        @NotBlank
        @Size(max = 100)
        String bankName,

        @NotBlank
        @Pattern(
                regexp = "^[A-Za-z0-9]{8}$",
                message = "IFSC code must be exactly 8 alphanumeric characters"
        )
        String ifscCode,

        @NotNull
        AccountType accountType,

        @Size(max = 50)
        String nickname,

        @NotNull
        BeneficiaryStatus status
) {
}
