package com.epam.finaltask.exception;

import org.springframework.http.HttpStatus;

public class VoucherStatusChangeNotAllowedException extends BusinessException {
    public VoucherStatusChangeNotAllowedException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
