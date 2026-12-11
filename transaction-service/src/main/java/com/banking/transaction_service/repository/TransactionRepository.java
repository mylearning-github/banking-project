package com.banking.transaction_service.repository;

import com.banking.transaction_service.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionReference(String transactionReference);

    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

    List<Transaction> findAllByAccountNumberOrderByCreatedAtDesc(String accountNumber);

    boolean existsByTransactionReference(String transactionReference);

    boolean existsByIdempotencyKey(String idempotencyKey);
}
