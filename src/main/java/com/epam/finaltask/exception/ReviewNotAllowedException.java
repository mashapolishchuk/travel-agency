package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class ReviewNotAllowedException extends BusinessException {
    public ReviewNotAllowedException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
