package com.epam.finaltask.exception.business;

import org.springframework.http.HttpStatus;

public class UserBlockedException extends BusinessException {
    public UserBlockedException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.FORBIDDEN, args);
    }
}
