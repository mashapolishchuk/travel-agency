package com.epam.finaltask.dto;

import com.epam.finaltask.config.WktParser;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;

@RequiredArgsConstructor
public class RoutePathValidator implements ConstraintValidator<RoutePathConstraint, String> {
    private final WktParser wktParser;

    @Override
    public void initialize(RoutePathConstraint constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        try {
            Geometry geometry = wktParser.parseWkt(value);
            return geometry instanceof LineString || geometry instanceof Point;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
