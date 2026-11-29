package com.epam.finaltask.exception.business;

import org.springframework.http.HttpStatus;

public class InvalidRoutePathException extends BusinessException {
    public InvalidRoutePathException(String messageKey, Throwable cause) {
        super(messageKey, HttpStatus.BAD_REQUEST, cause);
    }
}
