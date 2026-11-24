package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class TourUpdateNotAllowedException extends BusinessException {
    public TourUpdateNotAllowedException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.CONFLICT, args);
    }
}