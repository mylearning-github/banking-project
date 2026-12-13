package com.banking.account.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "account_transfers",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_account_transfer_idempotency_key",
                columnNames = "idempotency_key"
        )
)
public class AccountTransfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "source_account_number", nullable = false, length = 34)
    private String sourceAccountNumber;

    @Column(name = "destination_account_number", nullable = false, length = 34)
    private String destinationAccountNumber;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "source_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal sourceBalance;

    @Column(name = "destination_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal destinationBalance;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected AccountTransfer() {
    }

    public AccountTransfer(
            String idempotencyKey,
            Long customerId,
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount,
            String currency,
            BigDecimal sourceBalance,
            BigDecimal destinationBalance
    ) {
        this.idempotencyKey = idempotencyKey;
        this.customerId = customerId;
        this.sourceAccountNumber = sourceAccountNumber;
        this.destinationAccountNumber = destinationAccountNumber;
        this.amount = amount;
        this.currency = currency;
        this.sourceBalance = sourceBalance;
        this.destinationBalance = destinationBalance;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getSourceAccountNumber() {
        return sourceAccountNumber;
    }

    public String getDestinationAccountNumber() {
        return destinationAccountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getSourceBalance() {
        return sourceBalance;
    }

    public BigDecimal getDestinationBalance() {
        return destinationBalance;
    }
}
