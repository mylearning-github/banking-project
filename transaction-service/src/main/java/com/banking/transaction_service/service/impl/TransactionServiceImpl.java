package com.banking.transaction_service.service.impl;

import com.banking.transaction_service.client.AccountServiceClient;
import com.banking.transaction_service.dto.AccountBalanceTransactionRequest;
import com.banking.transaction_service.dto.AccountSummaryDto;
import com.banking.transaction_service.dto.TransactionRequestDto;
import com.banking.transaction_service.dto.TransactionResponseDto;
import com.banking.transaction_service.entity.Transaction;
import com.banking.transaction_service.enums.TransactionStatus;
import com.banking.transaction_service.exception.AccountOperationRejectedException;
import com.banking.transaction_service.exception.AccountServiceUnavailableException;
import com.banking.transaction_service.exception.TransactionConflictException;
import com.banking.transaction_service.repository.TransactionRepository;
import com.banking.transaction_service.service.TransactionService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountServiceClient accountServiceClient;

    public TransactionServiceImpl(
            TransactionRepository transactionRepository,
            AccountServiceClient accountServiceClient
    ) {
        this.transactionRepository = transactionRepository;
        this.accountServiceClient = accountServiceClient;
    }

    @Override
    public TransactionResponseDto create(TransactionRequestDto request) {
        AccountSummaryDto account = accountServiceClient.getAccount(request.accountId());
        Transaction transaction = transactionRepository
                .findByIdempotencyKey(request.idempotencyKey())
                .orElse(null);
        if (transaction == null) {
            transaction = newTransaction(request, account.accountNumber());
        }
        verifySameRequest(transaction, request, account.accountNumber());

        if (transaction.getTransactionStatus() == TransactionStatus.SUCCESS
                || transaction.getTransactionStatus() == TransactionStatus.FAILED) {
            return toResponse(transaction);
        }

        transaction.setFailureReason(null);
        transaction = save(transaction);

        try {
            account = accountServiceClient.applyBalanceTransaction(
                    request.accountId(),
                    new AccountBalanceTransactionRequest(
                            request.idempotencyKey(),
                            request.transactionType(),
                            request.amount(),
                            request.currency()
                    )
            );
        } catch (AccountOperationRejectedException exception) {
            transaction.setTransactionStatus(TransactionStatus.FAILED);
            transaction.setFailureReason(limitFailureReason(exception.getMessage()));
            transaction.setCompletedAt(LocalDateTime.now());
            return toResponse(save(transaction));
        } catch (AccountServiceUnavailableException exception) {
            throw exception;
        }

        transaction.setAccountNumber(account.accountNumber());
        transaction.setTransactionStatus(TransactionStatus.SUCCESS);
        transaction.setCompletedAt(LocalDateTime.now());
        return toResponse(save(transaction));
    }

    @Override
    public List<TransactionResponseDto> getAll() {
        return transactionRepository.findAll().stream()
                .map(TransactionServiceImpl::toResponse)
                .toList();
    }

    private Transaction newTransaction(TransactionRequestDto request, String accountNumber) {
        Transaction transaction = new Transaction();
        transaction.setTransactionReference("TXN-" + UUID.randomUUID());
        transaction.setIdempotencyKey(request.idempotencyKey());
        transaction.setAccountNumber(accountNumber);
        transaction.setTransactionType(request.transactionType());
        transaction.setAmount(request.amount());
        transaction.setCurrency(request.currency());
        transaction.setTransactionStatus(TransactionStatus.PENDING);
        transaction.setDescription(request.description());
        try {
            return save(transaction);
        } catch (DataIntegrityViolationException exception) {
            return transactionRepository.findByIdempotencyKey(request.idempotencyKey())
                    .orElseThrow(() -> new TransactionConflictException(
                            "Could not create transaction with the supplied idempotency key."
                    ));
        }
    }

    private Transaction save(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    private void verifySameRequest(
            Transaction transaction,
            TransactionRequestDto request,
            String accountNumber
    ) {
        if (transaction.getTransactionType() != request.transactionType()
                || transaction.getAmount().compareTo(request.amount()) != 0
                || !transaction.getCurrency().equals(request.currency())
                || !transaction.getAccountNumber().equals(accountNumber)
                || !Objects.equals(request.description(), transaction.getDescription())) {
            throw new TransactionConflictException(
                    "Idempotency key was already used for a different transaction."
            );
        }
    }

    private static TransactionResponseDto toResponse(Transaction transaction) {
        return new TransactionResponseDto(
                transaction.getId(),
                transaction.getTransactionReference(),
                transaction.getIdempotencyKey(),
                transaction.getAccountNumber(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getTransactionStatus(),
                transaction.getDescription(),
                transaction.getFailureReason(),
                transaction.getCreatedAt(),
                transaction.getCompletedAt()
        );
    }

    private static String limitFailureReason(String reason) {
        return reason.length() <= 500 ? reason : reason.substring(0, 500);
    }
}
