package com.mil.dashboard.execdashboard.exception;

import com.mil.dashboard.execdashboard.controller.HomeController;
import com.mil.dashboard.execdashboard.dto.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.view.RedirectView;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static boolean isApiRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri == null) {
            return false;
        }
        return uri.startsWith("/api/");
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public Object handleNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        log.error("Resource not found: {}", ex.getMessage());

        if (isApiRequest(request)) {
            ErrorResponse response = new ErrorResponse(
                    LocalDateTime.now(),
                    ex.getMessage(),
                    request.getRequestURI(),
                    ex.getErrorCode()
            );
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        request.getSession().setAttribute(HomeController.SESSION_FLASH_ERROR, "notfound");
        return new RedirectView("/", true);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Object handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request) {

        log.warn("Access denied: {}", ex.getMessage());

        if (isApiRequest(request)) {
            ErrorResponse response = new ErrorResponse(
                    LocalDateTime.now(),
                    ex.getMessage(),
                    request.getRequestURI(),
                    ex.getErrorCode()
            );
            return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
        }

        request.getSession().setAttribute(HomeController.SESSION_FLASH_ERROR, "access");
        return new RedirectView("/", true);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));

        log.warn("Validation failed: {}", message);

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                message.isEmpty() ? "Validation failed" : message,
                request.getRequestURI(),
                ErrorCode.ERR_GENERIC.name()
        );

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ReviewDateValidationException.class)
    public Object handleReviewDateValidation(
            ReviewDateValidationException ex,
            HttpServletRequest request) {

        log.warn("Review date validation: {}", ex.getMessage());

        if (isApiRequest(request)) {
            ErrorResponse response = new ErrorResponse(
                    LocalDateTime.now(),
                    ex.getMessage(),
                    request.getRequestURI(),
                    ErrorCode.ERR_INVALID_REVIEW_DATE.name()
            );
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        request.getSession().setAttribute(HomeController.SESSION_FLASH_ERROR, "reviewdate");
        return new RedirectView("/", true);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Void> handleNoResourceFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }

    @ExceptionHandler(Exception.class)
    public Object handleGeneric(
            Exception ex,
            HttpServletRequest request) {

        log.error("Unexpected error occurred", ex);

        if (isApiRequest(request)) {
            ErrorResponse response = new ErrorResponse(
                    LocalDateTime.now(),
                    "An unexpected error occurred",
                    request.getRequestURI(),
                    ErrorCode.ERR_GENERIC.name()
            );
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        request.getSession().setAttribute(HomeController.SESSION_FLASH_ERROR, "unexpected");
        return new RedirectView("/", true);
    }
}
