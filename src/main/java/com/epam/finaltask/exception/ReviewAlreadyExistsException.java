package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class ReviewAlreadyExistsException extends BusinessException {
    public ReviewAlreadyExistsException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
