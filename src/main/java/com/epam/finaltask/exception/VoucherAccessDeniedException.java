package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class VoucherAccessDeniedException extends BusinessException {
    public VoucherAccessDeniedException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
