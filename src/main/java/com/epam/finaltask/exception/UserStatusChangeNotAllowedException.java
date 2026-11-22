package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class UserStatusChangeNotAllowedException extends BusinessException {
    public UserStatusChangeNotAllowedException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
