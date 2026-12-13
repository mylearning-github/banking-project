package com.banking.payment_service.exception;

public class PaymentNotFoundException extends RuntimeException {

    public PaymentNotFoundException(String reference) {
        super("Payment with reference " + reference + " was not found.");
    }
}
