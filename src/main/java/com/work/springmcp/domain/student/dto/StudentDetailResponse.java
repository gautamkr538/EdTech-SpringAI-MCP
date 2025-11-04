package com.work.springmcp.domain.student.dto;

import com.work.springmcp.domain.student.entity.Student;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDetailResponse {

    private boolean success;
    private String message;
    private String errorCode;
    private Student student;
    private List<String> enrolledCourses;
    private Map<String, Object> recentProgress;

    // Helper method for successful response
    public static StudentDetailResponse success(Student student) {
        return StudentDetailResponse.builder()
                .success(true)
                .message("Student details retrieved successfully")
                .student(student)
                .build();
    }

    // Helper method for successful response with additional details
    public static StudentDetailResponse successWithDetails(
            Student student,
            List<String> enrolledCourses,
            Map<String, Object> recentProgress) {
        return StudentDetailResponse.builder()
                .success(true)
                .message("Student details retrieved successfully")
                .student(student)
                .enrolledCourses(enrolledCourses)
                .recentProgress(recentProgress)
                .build();
    }

    // Helper method for error response
    public static StudentDetailResponse error(String message, String errorCode) {
        return StudentDetailResponse.builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .build();
    }
}