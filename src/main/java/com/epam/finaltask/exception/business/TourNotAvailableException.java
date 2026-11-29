package com.epam.finaltask.exception.business;

import org.springframework.http.HttpStatus;

public class TourNotAvailableException extends BusinessException {
    public TourNotAvailableException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.CONFLICT, args);
    }
}
