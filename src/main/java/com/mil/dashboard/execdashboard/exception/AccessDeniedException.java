package com.mil.dashboard.execdashboard.exception;

public class AccessDeniedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String errorCode;

    public AccessDeniedException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}