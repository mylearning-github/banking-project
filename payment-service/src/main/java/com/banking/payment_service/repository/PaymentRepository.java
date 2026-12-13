package com.banking.payment_service.repository;

import com.banking.payment_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByPaymentReference(String paymentReference);

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    List<Payment> findAllByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Payment> findAllBySourceAccountNumberOrDestinationAccountNumberOrderByCreatedAtDesc(
            String sourceAccountNumber,
            String destinationAccountNumber
    );

    boolean existsByPaymentReference(String paymentReference);

    boolean existsByIdempotencyKey(String idempotencyKey);
}
