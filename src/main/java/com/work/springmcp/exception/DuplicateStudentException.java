package com.work.springmcp.exception;

public class DuplicateStudentException extends BusinessException {
    
    public DuplicateStudentException(String message) {
        super("DUPLICATE_STUDENT", message);
    }
}
