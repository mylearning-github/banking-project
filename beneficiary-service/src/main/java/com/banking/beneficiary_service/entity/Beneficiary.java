package com.banking.beneficiary_service.entity;

import com.banking.beneficiary_service.enums.AccountType;
import com.banking.beneficiary_service.enums.BeneficiaryStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "beneficiaries",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_beneficiary_reference",
                        columnNames = "beneficiary_reference"
                ),
                @UniqueConstraint(
                        name = "uk_beneficiary_customer_account",
                        columnNames = {"customer_id", "account_number"}
                )
        }
)
@Getter
@Setter
public class Beneficiary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 50)
    @Column(name = "beneficiary_reference", nullable = false, length = 50, unique = true)
    private String beneficiaryReference;

    @NotNull
    @Positive
    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @NotBlank
    @Size(max = 100)
    @Column(name = "beneficiary_name", nullable = false, length = 100)
    private String beneficiaryName;

    @NotBlank
    @Size(max = 34)
    @Column(name = "account_number", nullable = false, length = 34)
    private String accountNumber;

    @NotBlank
    @Size(max = 100)
    @Column(name = "bank_name", nullable = false, length = 100)
    private String bankName;

    @NotBlank
    @Pattern(
            regexp = "^[A-Za-z0-9]{8}$",
            message = "IFSC code must be exactly 8 alphanumeric characters"
    )
    @Column(name = "ifsc_code", nullable = false, length = 11)
    private String ifscCode;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 10)
    private AccountType accountType;

    @Size(max = 50)
    @Column(length = 50)
    private String nickname;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private BeneficiaryStatus status;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @NotNull
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
