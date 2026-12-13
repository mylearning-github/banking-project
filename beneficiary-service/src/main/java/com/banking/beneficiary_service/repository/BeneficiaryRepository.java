package com.banking.beneficiary_service.repository;

import com.banking.beneficiary_service.entity.Beneficiary;
import com.banking.beneficiary_service.enums.BeneficiaryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    Optional<Beneficiary> findByBeneficiaryReference(String beneficiaryReference);

    Optional<Beneficiary> findByCustomerIdAndId(Long customerId, Long id);

    Optional<Beneficiary> findByCustomerIdAndIdAndStatus(
            Long customerId,
            Long id,
            BeneficiaryStatus status
    );

    List<Beneficiary> findAllByCustomerId(Long customerId);

    boolean existsByCustomerIdAndAccountNumber(Long customerId, String accountNumber);

    boolean existsByBeneficiaryReference(String beneficiaryReference);
}
