package com.banking.account.exception;

public class AccountOperationRejectedException extends RuntimeException {

    public AccountOperationRejectedException(String message) {
        super(message);
    }
}
