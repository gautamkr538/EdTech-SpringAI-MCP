package com.work.springmcp.exception;

public class CourseFullException extends BusinessException {
    
    public CourseFullException(Long courseId, String message) {
        super("COURSE_FULL", message);
    }
}
