package com.epam.finaltask.exception;


import org.springframework.http.HttpStatus;

public class TourNotFoundException extends BusinessException {
    public TourNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
