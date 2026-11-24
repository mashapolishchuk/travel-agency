package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class VoucherAccessDeniedException extends BusinessException {
    public VoucherAccessDeniedException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.FORBIDDEN, args);
    }
}
