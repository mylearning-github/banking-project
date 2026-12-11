package com.banking.account.dto;

import com.banking.account.enums.AccountStatus;
import com.banking.account.enums.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class AccountRequestDto {

    @NotNull
    @Positive
    private Long customerId;

    @NotNull
    private AccountType accountType;

    @Size(max = 20)
    private String branchCode;

    @Size(max = 11)
    @Pattern(
            regexp = "^[A-Z]{4}0[A-Z0-9]{6}$",
            message = "IFSC code must be 11 characters in the format ABCD0XXXXXX"
    )
    private String ifscCode;

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 17, fraction = 2)
    private BigDecimal balance;

    @NotBlank
    @Pattern(regexp = "[A-Z]{3}", message = "Currency must be a 3-letter uppercase code")
    private String currency;

    @NotNull
    private AccountStatus accountStatus;
}
