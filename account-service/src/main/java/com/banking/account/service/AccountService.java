package com.banking.account.service;

import com.banking.account.entity.Account;
import com.banking.account.dto.BalanceTransactionRequestDto;

import java.util.List;

public interface AccountService {

    Account create(Account account);

    Account getById(Long id);

    Account getByAccountNumber(String accountNumber);

    List<Account> getByCustomerId(Long customerId);

    List<Account> getAll();

    Account update(Long id, Account account);

    Account applyBalanceTransaction(Long id, BalanceTransactionRequestDto request);

    void delete(Long id);
}
