package com.mil.dashboard.execdashboard.validation;

import com.mil.dashboard.execdashboard.exception.ReviewDateValidationException;

import java.time.LocalDate;

public final class ReviewDateRules {

    private ReviewDateRules() {
    }

    public static void assertValid(LocalDate startDate, LocalDate reviewDate, LocalDate dueDate) {
        if (startDate == null || reviewDate == null || dueDate == null) {
            return;
        }
        if (reviewDate.isBefore(startDate)) {
            throw new ReviewDateValidationException("Review date cannot be before start date");
        }
        if (reviewDate.isAfter(dueDate)) {
            throw new ReviewDateValidationException("Review date cannot be after due date");
        }
    }
}
