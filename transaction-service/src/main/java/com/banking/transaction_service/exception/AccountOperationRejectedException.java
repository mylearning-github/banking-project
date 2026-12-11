package com.banking.transaction_service.exception;

public class AccountOperationRejectedException extends RuntimeException {

    public AccountOperationRejectedException(String message) {
        super(message);
    }
}
