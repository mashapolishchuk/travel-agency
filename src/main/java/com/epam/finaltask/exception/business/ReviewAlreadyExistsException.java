package com.epam.finaltask.exception.business;

import org.springframework.http.HttpStatus;

public class ReviewAlreadyExistsException extends BusinessException {
    public ReviewAlreadyExistsException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.CONFLICT, args);
    }
}
