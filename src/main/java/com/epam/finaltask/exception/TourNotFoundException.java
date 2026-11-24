package com.epam.finaltask.exception;


import org.springframework.http.HttpStatus;

public class TourNotFoundException extends BusinessException {
    public TourNotFoundException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.NOT_FOUND, args);
    }
}
