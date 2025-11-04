package com.work.springmcp.shared.dto;

import com.work.springmcp.domain.student.entity.Student;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDetailResponse {
    private boolean success;
    private String message;
    private Student student;
}
