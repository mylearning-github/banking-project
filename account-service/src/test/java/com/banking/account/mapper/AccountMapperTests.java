package com.banking.account.mapper;

import com.banking.account.dto.AccountRequestDto;
import com.banking.account.entity.Account;
import com.banking.account.enums.AccountStatus;
import com.banking.account.enums.AccountType;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AccountMapperTests {

    private final AccountMapper accountMapper = new AccountMapper(new ModelMapper());

    @Test
    void mapsRequestRecordToAccountEntity() {
        AccountRequestDto request = new AccountRequestDto();
        request.setCustomerId(1L);
        request.setAccountType(AccountType.SAVINGS);
        request.setBranchCode("BRANCH01");
        request.setIfscCode("ABCD0123456");
        request.setBalance(new BigDecimal("100.00"));
        request.setCurrency("INR");
        request.setAccountStatus(AccountStatus.ACTIVE);

        Account account = accountMapper.toEntity(request);

        assertNull(account.getId());
        assertEquals(1L, account.getCustomerId());
        assertEquals(AccountType.SAVINGS, account.getAccountType());
        assertEquals("BRANCH01", account.getBranchCode());
        assertEquals("ABCD0123456", account.getIfscCode());
        assertEquals(new BigDecimal("100.00"), account.getBalance());
        assertEquals("INR", account.getCurrency());
        assertEquals(AccountStatus.ACTIVE, account.getAccountStatus());
    }
}
