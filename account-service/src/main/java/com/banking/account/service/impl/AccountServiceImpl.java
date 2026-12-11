package com.banking.account.service.impl;

import com.banking.account.entity.Account;
import com.banking.account.client.CustomerServiceClient;
import com.banking.account.exception.AccountConflictException;
import com.banking.account.exception.AccountNotFoundException;
import com.banking.account.repository.AccountRepository;
import com.banking.account.service.AccountService;
import com.banking.account.utility.AccountNumberGenerator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountNumberGenerator accountNumberGenerator;
    private final CustomerServiceClient customerServiceClient;

    public AccountServiceImpl(
            AccountRepository accountRepository,
            AccountNumberGenerator accountNumberGenerator,
            CustomerServiceClient customerServiceClient
    ) {
        this.accountRepository = accountRepository;
        this.accountNumberGenerator = accountNumberGenerator;
        this.customerServiceClient = customerServiceClient;
    }

    @Override
    public Account create(Account account) {
        requireAccount(account);
        customerServiceClient.verifyCustomerExists(account.getCustomerId());
        account.setId(null);
        account.setAccountNumber(accountNumberGenerator.generateUniqueAccountNumber());
        return save(account);
    }

    @Override
    public Account getById(Long id) {
        requireId(id);
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

    @Override
    public Account getByAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number must not be blank.");
        }
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    @Override
    public List<Account> getByCustomerId(Long customerId) {
        requireId(customerId);
        return accountRepository.findAllByCustomerId(customerId);
    }

    @Override
    public List<Account> getAll() {
        return accountRepository.findAll();
    }

    @Override
    public Account update(Long id, Account account) {
        requireId(id);
        requireAccount(account);

        Account existing = getById(id);
        customerServiceClient.verifyCustomerExists(account.getCustomerId());
        existing.setCustomerId(account.getCustomerId());
        existing.setAccountType(account.getAccountType());
        existing.setBranchCode(account.getBranchCode());
        existing.setIfscCode(account.getIfscCode());
        existing.setBalance(account.getBalance());
        existing.setCurrency(account.getCurrency());
        existing.setAccountStatus(account.getAccountStatus());

        return save(existing);
    }

    @Override
    public void delete(Long id) {
        accountRepository.delete(getById(id));
    }

    private Account save(Account account) {
        try {
            return accountRepository.save(account);
        } catch (ObjectOptimisticLockingFailureException exception) {
            throw new AccountConflictException(
                    "Account was modified or deleted by another request. Reload and retry.",
                    exception
            );
        } catch (DataIntegrityViolationException exception) {
            throw new AccountConflictException(
                    "Account conflicts with an existing record or database constraint.",
                    exception
            );
        }
    }

    private void requireAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account must not be null.");
        }
    }

    private void requireId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Id must be a positive number.");
        }
    }
}
