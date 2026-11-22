package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class UserBlockedException extends BusinessException {
    public UserBlockedException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
