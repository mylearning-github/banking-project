package com.banking.beneficiary_service.exception;

public class RelatedCustomerNotFoundException extends RuntimeException {

    public RelatedCustomerNotFoundException(Long customerId) {
        super("Customer " + customerId + " was not found.");
    }
}
