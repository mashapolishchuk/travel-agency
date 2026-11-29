package com.epam.finaltask.exception.business;

import org.springframework.http.HttpStatus;

public class TourCapacityExceededException extends BusinessException {
    public TourCapacityExceededException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.BAD_REQUEST, args);
    }
}
