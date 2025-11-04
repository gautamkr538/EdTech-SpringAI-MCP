package com.work.springmcp.domain.student.dto;

import com.work.springmcp.domain.student.entity.Student;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class StudentCreationResponse {
    private boolean success;
    private String message;
    private Student student;
    private List<String> nextSteps;
}
