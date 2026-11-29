package com.epam.finaltask.exception.business;

import org.springframework.http.HttpStatus;

public class VoucherStatusChangeNotAllowedException extends BusinessException {
    public VoucherStatusChangeNotAllowedException(String messageKey, Object... args) {
        super(messageKey, HttpStatus.CONFLICT, args);
    }
}
