package com.banking.notification_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class NotificationNotRetryableException extends RuntimeException {

    public NotificationNotRetryableException(String message) {
        super(message);
    }
}
