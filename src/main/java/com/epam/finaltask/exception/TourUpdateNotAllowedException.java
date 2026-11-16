package com.epam.finaltask.exception;

public class TourUpdateNotAllowedException extends RuntimeException {
    public TourUpdateNotAllowedException(String message) {
        super(message);
    }
}