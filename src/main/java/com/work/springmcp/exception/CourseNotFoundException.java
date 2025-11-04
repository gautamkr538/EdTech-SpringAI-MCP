package com.work.springmcp.exception;

public class CourseNotFoundException extends BusinessException {
    
    public CourseNotFoundException(Long courseId, String userMessage) {
        super("COURSE_NOT_FOUND", userMessage);
    }
}
