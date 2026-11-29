package com.epam.finaltask.exception.business;


import org.springframework.http.HttpStatus;

public class TourNotFoundException extends BusinessException {
    public TourNotFoundException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.NOT_FOUND, args);
    }
}
