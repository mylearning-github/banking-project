package com.banking.account.service.impl;

import com.banking.account.client.CustomerServiceClient;
import com.banking.account.dto.AccountTransferRequestDto;
import com.banking.account.dto.AccountTransferResponseDto;
import com.banking.account.dto.BalanceTransactionRequestDto;
import com.banking.account.entity.Account;
import com.banking.account.entity.AccountTransfer;
import com.banking.account.entity.BalanceTransaction;
import com.banking.account.enums.AccountStatus;
import com.banking.account.enums.BalanceTransactionType;
import com.banking.account.exception.AccountConflictException;
import com.banking.account.exception.AccountNotFoundException;
import com.banking.account.exception.AccountOperationRejectedException;
import com.banking.account.repository.AccountRepository;
import com.banking.account.repository.AccountTransferRepository;
import com.banking.account.repository.BalanceTransactionRepository;
import com.banking.account.service.AccountService;
import com.banking.account.utility.AccountNumberGenerator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;

@Service
@Validated
public class AccountServiceImpl implements AccountService {

    private static final BigDecimal MAX_BALANCE = new BigDecimal("99999999999999999.99");

    private final AccountRepository accountRepository;
    private final BalanceTransactionRepository balanceTransactionRepository;
    private final AccountTransferRepository accountTransferRepository;
    private final AccountNumberGenerator accountNumberGenerator;
    private final CustomerServiceClient customerServiceClient;

    public AccountServiceImpl(
            AccountRepository accountRepository,
            BalanceTransactionRepository balanceTransactionRepository,
            AccountTransferRepository accountTransferRepository,
            AccountNumberGenerator accountNumberGenerator,
            CustomerServiceClient customerServiceClient
    ) {
        this.accountRepository = accountRepository;
        this.balanceTransactionRepository = balanceTransactionRepository;
        this.accountTransferRepository = accountTransferRepository;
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
    @Transactional
    public Account update(Long id, Account account) {
        requireId(id);
        requireAccount(account);

        Account existing = accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        customerServiceClient.verifyCustomerExists(account.getCustomerId());
        existing.setCustomerId(account.getCustomerId());
        existing.setAccountType(account.getAccountType());
        existing.setBranchCode(account.getBranchCode());
        existing.setIfscCode(account.getIfscCode());
        existing.setCurrency(account.getCurrency());
        existing.setAccountStatus(account.getAccountStatus());
        return save(existing);
    }

    @Override
    @Transactional
    public Account applyBalanceTransaction(Long id, BalanceTransactionRequestDto request) {
        requireId(id);
        if (request == null) {
            throw new IllegalArgumentException("Balance transaction must not be null.");
        }

        Account account = accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        BalanceTransaction previous = balanceTransactionRepository
                .findByIdempotencyKey(request.idempotencyKey())
                .orElse(null);
        if (previous != null) {
            if (!previous.getAccountId().equals(id)
                    || previous.getTransactionType() != request.transactionType()
                    || previous.getAmount().compareTo(request.amount()) != 0
                    || !previous.getCurrency().equals(request.currency())) {
                throw new AccountConflictException(
                        "Idempotency key was already used for a different balance transaction."
                );
            }
            return account;
        }

        if (account.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new AccountOperationRejectedException("Only active accounts can transact.");
        }
        if (!account.getCurrency().equals(request.currency())) {
            throw new AccountOperationRejectedException(
                    "Transaction currency does not match the account currency."
            );
        }
        if (request.transactionType() == BalanceTransactionType.DEBIT
                && account.getBalance().compareTo(request.amount()) < 0) {
            throw new AccountOperationRejectedException("Insufficient account balance.");
        }

        BigDecimal updatedBalance = request.transactionType() == BalanceTransactionType.CREDIT
                ? account.getBalance().add(request.amount())
                : account.getBalance().subtract(request.amount());
        if (updatedBalance.compareTo(MAX_BALANCE) > 0) {
            throw new AccountOperationRejectedException(
                    "Transaction would exceed the maximum account balance."
            );
        }
        account.setBalance(updatedBalance);
        accountRepository.save(account);
        balanceTransactionRepository.save(new BalanceTransaction(
                request.idempotencyKey(),
                id,
                request.transactionType(),
                request.amount(),
                request.currency()
        ));
        return account;
    }

    @Override
    @Transactional
    public AccountTransferResponseDto transfer(AccountTransferRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Transfer request must not be null.");
        }
        if (request.sourceAccountNumber().equals(request.destinationAccountNumber())) {
            throw new AccountOperationRejectedException(
                    "Source and destination accounts must be different."
            );
        }

        AccountTransfer previous = accountTransferRepository
                .findByIdempotencyKey(request.idempotencyKey())
                .orElse(null);
        if (previous != null) {
            verifySameTransfer(previous, request);
            return toTransferResponse(previous);
        }

        String firstAccountNumber = request.sourceAccountNumber()
                .compareTo(request.destinationAccountNumber()) < 0
                ? request.sourceAccountNumber()
                : request.destinationAccountNumber();
        String secondAccountNumber = firstAccountNumber.equals(request.sourceAccountNumber())
                ? request.destinationAccountNumber()
                : request.sourceAccountNumber();
        Account firstAccount = accountRepository.findByAccountNumberForUpdate(firstAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException(firstAccountNumber));
        Account secondAccount = accountRepository.findByAccountNumberForUpdate(secondAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException(secondAccountNumber));

        Account source = firstAccount.getAccountNumber().equals(request.sourceAccountNumber())
                ? firstAccount : secondAccount;
        Account destination = firstAccount.getAccountNumber()
                .equals(request.destinationAccountNumber()) ? firstAccount : secondAccount;
        if (!request.customerId().equals(source.getCustomerId())) {
            throw new AccountOperationRejectedException(
                    "Customer is not authorized to debit the source account."
            );
        }
        if (source.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new AccountOperationRejectedException(
                    "Source account must be active to make a transfer."
            );
        }
        if (destination.getAccountStatus() == AccountStatus.CLOSED) {
            throw new AccountOperationRejectedException(
                    "Transfers cannot be credited to a closed destination account."
            );
        }
        if (!request.currency().equals(source.getCurrency())
                || !request.currency().equals(destination.getCurrency())) {
            throw new AccountOperationRejectedException(
                    "Transfer currency must match both account currencies."
            );
        }
        if (source.getBalance().compareTo(request.amount()) < 0) {
            throw new AccountOperationRejectedException("Insufficient account balance.");
        }

        BigDecimal sourceBalance = source.getBalance().subtract(request.amount());
        BigDecimal destinationBalance = destination.getBalance().add(request.amount());
        if (destinationBalance.compareTo(MAX_BALANCE) > 0) {
            throw new AccountOperationRejectedException(
                    "Transfer would exceed the maximum destination account balance."
            );
        }

        source.setBalance(sourceBalance);
        destination.setBalance(destinationBalance);
        accountRepository.save(source);
        accountRepository.save(destination);
        AccountTransfer transfer = accountTransferRepository.saveAndFlush(new AccountTransfer(
                request.idempotencyKey(),
                request.customerId(),
                request.sourceAccountNumber(),
                request.destinationAccountNumber(),
                request.amount(),
                request.currency(),
                sourceBalance,
                destinationBalance
        ));
        return toTransferResponse(transfer);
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

    private void verifySameTransfer(AccountTransfer previous, AccountTransferRequestDto request) {
        if (!previous.getCustomerId().equals(request.customerId())
                || !previous.getSourceAccountNumber().equals(request.sourceAccountNumber())
                || !previous.getDestinationAccountNumber()
                        .equals(request.destinationAccountNumber())
                || previous.getAmount().compareTo(request.amount()) != 0
                || !previous.getCurrency().equals(request.currency())) {
            throw new AccountConflictException(
                    "Idempotency key was already used for a different account transfer."
            );
        }
    }

    private static AccountTransferResponseDto toTransferResponse(AccountTransfer transfer) {
        return new AccountTransferResponseDto(
                transfer.getIdempotencyKey(),
                transfer.getSourceAccountNumber(),
                transfer.getDestinationAccountNumber(),
                transfer.getSourceBalance(),
                transfer.getDestinationBalance()
        );
    }
}
