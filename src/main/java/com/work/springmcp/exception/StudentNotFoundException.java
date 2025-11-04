package com.work.springmcp.exception;

public class StudentNotFoundException extends BusinessException {
    
    public StudentNotFoundException(Long studentId, String userMessage) {
        super("STUDENT_NOT_FOUND", userMessage);
    }
}
