package com.epam.finaltask.aspect;


import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.security.Principal;
import java.util.Arrays;
import java.util.stream.Collectors;


@Aspect
@Component
@Profile("default")
public class LoggingAspect {



    @Pointcut("within(com.epam.finaltask.service..*)  && !within(com.epam.finaltask.service.impl.AuthServiceImpl)")
    public void serviceLayer() {}

    @Pointcut("within(com.epam.finaltask.controller..*) || within(com.epam.finaltask.restcontroller..*)")
    public void controllerLayer() {}




    @Around("serviceLayer()")
    public Object logServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        Logger targetLogger = LoggerFactory.getLogger(joinPoint.getTarget().getClass());
        String methodName = joinPoint.getSignature().getName();

        if (targetLogger.isDebugEnabled()) {
            targetLogger.debug("enter {}() with args = [{}]", methodName, joinPoint.getArgs());
        }
        long startTime = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;

            if (targetLogger.isDebugEnabled()) {
                targetLogger.debug("exit {}(), execution time: {}ms", methodName, executionTime);
            }
            return result;
        }catch (Throwable ex) {
            long executionTime = System.currentTimeMillis() - startTime;
            targetLogger.warn("<! {} with args = [{}] failed after {} ms", methodName, joinPoint.getArgs(), executionTime);
            throw ex;
        }
    }


    @Around("controllerLayer()")
    public Object logControllerMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        Logger targetLogger = LoggerFactory.getLogger(joinPoint.getTarget().getClass());
        String methodName = joinPoint.getSignature().getName();
        String args = formatMethodArgs(joinPoint.getArgs());
        if (targetLogger.isDebugEnabled()) {
            targetLogger.debug("-> {}() with args = [{}]", methodName, args);
        }
        Object viewResult = joinPoint.proceed();

        if (targetLogger.isDebugEnabled()) {
            targetLogger.debug("<- {}() returned = '{}'", methodName, viewResult);
        }

        return viewResult;
    }

    private String formatMethodArgs(Object[] args) {
        if (args == null || args.length == 0){
            return "";
        }
        return Arrays.stream(args)
                .map(arg -> switch (arg) {
                    case null -> "null";
                    case Model ignored -> "[Model]";
                    case BindingResult br -> "[BindingResult: errors=" + br.hasErrors() + "]";
                    case ServletRequest ignored -> "[HttpServletRequest]";
                    case ServletResponse ignored -> "[HttpServletResponse]";
                    case Principal p -> "[Principal: " + p.getName() + "]";
                    default -> arg.toString();
                })
                .collect(Collectors.joining(", "));

    }





}
