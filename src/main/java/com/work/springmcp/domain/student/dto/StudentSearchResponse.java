package com.work.springmcp.domain.student.dto;

import com.work.springmcp.domain.student.entity.Student;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentSearchResponse {
    
    private boolean success;
    private String message;
    private String errorCode;
    private List<Student> students;
    private Integer totalCount;
    
    // Helper method
    public static StudentSearchResponse success(List<Student> students) {
        return StudentSearchResponse.builder()
                .success(true)
                .message("Found " + students.size() + " student(s)")
                .students(students)
                .totalCount(students.size())
                .build();
    }
    
    public static StudentSearchResponse empty(String searchTerm) {
        return StudentSearchResponse.builder()
                .success(false)
                .message("No students found matching '" + searchTerm + "'")
                .errorCode("NO_RESULTS_FOUND")
                .students(List.of())
                .totalCount(0)
                .build();
    }
}
