package com.banking.account.repository;

import com.banking.account.entity.BalanceTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BalanceTransactionRepository extends JpaRepository<BalanceTransaction, Long> {

    Optional<BalanceTransaction> findByIdempotencyKey(String idempotencyKey);
}
