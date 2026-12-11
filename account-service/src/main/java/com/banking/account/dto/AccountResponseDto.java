package com.banking.account.dto;

import com.banking.account.enums.AccountStatus;
import com.banking.account.enums.AccountType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class AccountResponseDto {

    private Long id;
    private String accountNumber;
    private Long customerId;
    private AccountType accountType;
    private String branchCode;
    private String ifscCode;
    private BigDecimal balance;
    private String currency;
    private AccountStatus accountStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
