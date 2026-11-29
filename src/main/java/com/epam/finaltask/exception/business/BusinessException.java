package com.epam.finaltask.exception.business;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Повідомлення для користувача задається ключем messages*.properties (messageKey + args),
 * а не готовим текстом: мову обирає обробник винятків за поточною локаллю запиту.
 * getMessage() повертає ключ і призначений лише для логів.
 */
@Getter
public abstract class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String messageKey;
    private final transient Object[] args;

    protected BusinessException(String messageKey, HttpStatus status, Object... args) {
        super(messageKey);
        this.status = status;
        this.messageKey = messageKey;
        this.args = args;
    }

    protected BusinessException(String messageKey, HttpStatus status, Throwable cause, Object... args) {
        super(messageKey, cause);
        this.status = status;
        this.messageKey = messageKey;
        this.args = args;
    }
}
