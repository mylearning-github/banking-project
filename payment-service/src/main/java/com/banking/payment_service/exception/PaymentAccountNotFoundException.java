package com.banking.payment_service.exception;

public class PaymentAccountNotFoundException extends RuntimeException {

    public PaymentAccountNotFoundException(String accountNumber) {
        super("Account " + accountNumber + " was not found.");
    }
}
