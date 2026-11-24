package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class VoucherStatusChangeNotAllowedException extends BusinessException {
    public VoucherStatusChangeNotAllowedException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.CONFLICT, args);
    }
}
