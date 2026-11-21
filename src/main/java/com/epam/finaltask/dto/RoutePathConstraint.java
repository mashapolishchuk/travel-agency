package com.epam.finaltask.dto;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = RoutePathValidator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RoutePathConstraint {
    String message() default "Invalid geometry types: Only point or linestring is applicable here";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
