package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class InvalidRoutePathException extends BusinessException {
    public InvalidRoutePathException(String message, Throwable cause) {
        super(message, HttpStatus.BAD_REQUEST, cause);
    }
}
