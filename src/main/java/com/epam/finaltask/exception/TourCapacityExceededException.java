package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class TourCapacityExceededException extends BusinessException {
    public TourCapacityExceededException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
