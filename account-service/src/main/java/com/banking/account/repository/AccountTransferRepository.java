package com.banking.account.repository;

import com.banking.account.entity.AccountTransfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountTransferRepository extends JpaRepository<AccountTransfer, Long> {

    Optional<AccountTransfer> findByIdempotencyKey(String idempotencyKey);
}
