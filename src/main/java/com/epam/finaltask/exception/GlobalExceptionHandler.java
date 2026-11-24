package com.epam.finaltask.exception;

import com.epam.finaltask.config.MessageResolver;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.support.RequestContextUtils;
import org.springframework.web.servlet.view.RedirectView;

import java.net.URI;
import java.util.Date;

@Slf4j
@ControllerAdvice(basePackages = "com.epam.finaltask.controller")
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private static final String ERROR_MESSAGE_KEY = "errorMessage";
    private static final String GENERIC_ERROR_VIEW = "error/error";

    private final MessageResolver messages;
    private final ErrorMessages errorMessages;

    @ExceptionHandler(BusinessException.class)
    public ModelAndView handleBusinessException(BusinessException ex, HttpServletRequest request) {
        log.warn("Business error on {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getMessage());
        String localizedMessage = messages.get(ex.getMessageKey(), ex.getArgs());
        if (isReadRequest(request)) {
            return errorPage(ex.getStatus(), localizedMessage, request);
        }
        return redirectBackWithError(localizedMessage, request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        if (isAnonymous()) {
            return new ModelAndView(new RedirectView("/login", true));
        }
        log.warn("Access denied on {} {}", request.getMethod(), request.getRequestURI());
        return errorPage(HttpStatus.FORBIDDEN, null, request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ModelAndView handleAuthentication(AuthenticationException ex) {
        return new ModelAndView(new RedirectView("/login", true));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView handleNoResource(NoResourceFoundException ex, HttpServletRequest request) {
        return errorPage(HttpStatus.NOT_FOUND, null, request);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ModelAndView handleBadRequest(Exception ex, HttpServletRequest request) {
        log.warn("Bad request on {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getMessage());
        return errorPage(HttpStatus.BAD_REQUEST, messages.get("error.http.400.params"), request);
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleAny(Exception ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        if (ex instanceof ErrorResponse errorResponse) {
            HttpStatus resolved = HttpStatus.resolve(errorResponse.getStatusCode().value());
            status = resolved != null ? resolved : status;
        }
        if (status.is5xxServerError()) {
            log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        } else {
            log.warn("Request error on {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getMessage());
        }
        return errorPage(status, null, request);
    }

    private ModelAndView errorPage(HttpStatus status, String message, HttpServletRequest request) {
        String safeMessage = StringUtils.hasText(message) ? message : errorMessages.forStatus(status.value());
        ModelAndView modelAndView = new ModelAndView(viewFor(status));
        modelAndView.setStatus(status);
        modelAndView.addObject("status", status.value());
        modelAndView.addObject("error", status.getReasonPhrase());
        modelAndView.addObject("message", safeMessage);
        modelAndView.addObject("path", request.getRequestURI());
        modelAndView.addObject("timestamp", new Date());
        return modelAndView;
    }

    private String viewFor(HttpStatus status) {
        return switch (status) {
            case FORBIDDEN -> "error/403";
            case NOT_FOUND -> "error/404";
            case INTERNAL_SERVER_ERROR -> "error/500";
            default -> GENERIC_ERROR_VIEW;
        };
    }

    private ModelAndView redirectBackWithError(String message, HttpServletRequest request) {
        RequestContextUtils.getOutputFlashMap(request).put(ERROR_MESSAGE_KEY, message);
        RedirectView redirectView = new RedirectView(resolveRedirectTarget(request), true);
        redirectView.setExpandUriTemplateVariables(false);
        return new ModelAndView(redirectView);
    }

    private String resolveRedirectTarget(HttpServletRequest request) {
        String referer = request.getHeader(HttpHeaders.REFERER);
        if (!StringUtils.hasText(referer)) {
            return "/";
        }
        try {
            URI uri = URI.create(referer);
            boolean sameHost = uri.getHost() == null || uri.getHost().equalsIgnoreCase(request.getServerName());
            if (!sameHost || !StringUtils.hasText(uri.getRawPath())) {
                return "/";
            }
            String path = uri.getRawPath();
            String contextPath = request.getContextPath();
            if (StringUtils.hasText(contextPath) && path.startsWith(contextPath)) {
                path = path.substring(contextPath.length());
            }
            if (!path.startsWith("/") || path.startsWith("//")) {
                return "/";
            }
            return uri.getRawQuery() != null ? path + "?" + uri.getRawQuery() : path;
        } catch (IllegalArgumentException e) {
            return "/";
        }
    }

    private boolean isReadRequest(HttpServletRequest request) {
        return HttpMethod.GET.matches(request.getMethod()) || HttpMethod.HEAD.matches(request.getMethod());
    }

    private boolean isAnonymous() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null || authentication instanceof AnonymousAuthenticationToken;
    }
}
