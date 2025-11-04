package com.work.springmcp.shared.dto;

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
public class StudentCreationResponse {
    private boolean success;
    private String message;
    private Student student;
    private List<String> nextSteps;
}
