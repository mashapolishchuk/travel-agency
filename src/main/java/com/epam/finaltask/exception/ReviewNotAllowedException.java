package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class ReviewNotAllowedException extends BusinessException {
    public ReviewNotAllowedException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.FORBIDDEN, args);
    }
}
