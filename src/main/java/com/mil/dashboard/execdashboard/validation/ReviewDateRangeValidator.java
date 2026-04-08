package com.mil.dashboard.execdashboard.validation;

import com.mil.dashboard.execdashboard.dto.TaskRequestDTO;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class ReviewDateRangeValidator implements ConstraintValidator<ValidReviewDateRange, TaskRequestDTO> {

    @Override
    public boolean isValid(TaskRequestDTO dto, ConstraintValidatorContext context) {
        if (dto == null) {
            return true;
        }
        LocalDate start = dto.getStartDate();
        LocalDate review = dto.getReviewDate();
        LocalDate due = dto.getDueDate();
        if (start == null || review == null || due == null) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        if (review.isBefore(start)) {
            context.buildConstraintViolationWithTemplate("Review date cannot be before start date")
                    .addPropertyNode("reviewDate")
                    .addConstraintViolation();
            return false;
        }
        if (review.isAfter(due)) {
            context.buildConstraintViolationWithTemplate("Review date cannot be after due date")
                    .addPropertyNode("reviewDate")
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}
