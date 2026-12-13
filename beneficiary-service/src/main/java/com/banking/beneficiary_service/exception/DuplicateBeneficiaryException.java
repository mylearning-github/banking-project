package com.banking.beneficiary_service.exception;

public class DuplicateBeneficiaryException extends RuntimeException {

    public DuplicateBeneficiaryException(Long customerId) {
        super("This account number is already registered for customer " + customerId + ".");
    }
}
