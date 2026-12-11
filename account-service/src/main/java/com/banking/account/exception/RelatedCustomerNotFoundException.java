package com.banking.account.exception;

public class RelatedCustomerNotFoundException extends RuntimeException {

    public RelatedCustomerNotFoundException(Long customerId) {
        super("Customer not found with id: " + customerId);
    }
}
