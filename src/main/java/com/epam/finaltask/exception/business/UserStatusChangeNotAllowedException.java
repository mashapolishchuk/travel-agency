package com.epam.finaltask.exception.business;

import org.springframework.http.HttpStatus;

public class UserStatusChangeNotAllowedException extends BusinessException {
    public UserStatusChangeNotAllowedException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.FORBIDDEN, args);
    }
}
