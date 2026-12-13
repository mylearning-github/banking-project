package com.banking.payment_service.exception;

public class PaymentCustomerNotFoundException extends RuntimeException {

    public PaymentCustomerNotFoundException(Long customerId) {
        super("Customer " + customerId + " was not found.");
    }
}
