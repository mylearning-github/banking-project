package com.banking.beneficiary_service.exception;

public class BeneficiaryNotFoundException extends RuntimeException {

    public BeneficiaryNotFoundException(Long beneficiaryId, Long customerId) {
        super("Beneficiary " + beneficiaryId + " was not found for customer " + customerId + ".");
    }
}
