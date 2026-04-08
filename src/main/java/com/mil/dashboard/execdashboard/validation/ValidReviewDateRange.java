package com.mil.dashboard.execdashboard.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Target(TYPE)
@Retention(RUNTIME)
@Documented
@Constraint(validatedBy = ReviewDateRangeValidator.class)
public @interface ValidReviewDateRange {

    String message() default "Invalid review date range";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
