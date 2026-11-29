package com.epam.finaltask.exception.business;

import org.springframework.http.HttpStatus;

public class VoucherNotFoundException extends BusinessException {
    public VoucherNotFoundException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.NOT_FOUND, args);
    }
}
