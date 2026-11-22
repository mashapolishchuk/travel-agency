package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class TourNotAvailableException extends BusinessException {
    public TourNotAvailableException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
