package com.epam.finaltask.exception.business;

import org.springframework.http.HttpStatus;

public class TourUpdateNotAllowedException extends BusinessException {
    public TourUpdateNotAllowedException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.CONFLICT, args);
    }
}