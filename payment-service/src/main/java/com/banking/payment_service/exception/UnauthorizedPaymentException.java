package com.banking.payment_service.exception;

public class UnauthorizedPaymentException extends RuntimeException {

    public UnauthorizedPaymentException() {
        super("Customer is not authorized to debit the source account.");
    }
}
