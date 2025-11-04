package com.work.springmcp.exception;

public class DuplicateEnrollmentException extends BusinessException {
    
    public DuplicateEnrollmentException(String message) {
        super("DUPLICATE_ENROLLMENT", message);
    }
}
