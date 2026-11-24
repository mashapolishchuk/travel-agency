package com.epam.finaltask.exception;

import com.epam.finaltask.config.MessageResolver;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Має пріоритет над GlobalExceptionHandler, щоб fetch-запити отримували JSON, а не HTML/redirect
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "com.epam.finaltask.restcontroller")
@RequiredArgsConstructor
public class RestExceptionHandler {

    private final MessageResolver messages;

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusinessException(BusinessException ex, HttpServletRequest request) {
        log.warn("Business error on {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getMessage());
        return ProblemDetail.forStatusAndDetail(ex.getStatus(), messages.get(ex.getMessageKey(), ex.getArgs()));
    }
}
