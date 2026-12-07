package com.banking.customer.exception;

public class CustomerConflictException extends RuntimeException {

    public CustomerConflictException(String message) {
        super(message);
    }

    public CustomerConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
