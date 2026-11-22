package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class VoucherNotFoundException extends BusinessException {
    public VoucherNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
