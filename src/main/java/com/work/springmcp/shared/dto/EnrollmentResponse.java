package com.work.springmcp.shared.dto;

import com.work.springmcp.domain.course.entity.Enrollment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentResponse {
    private boolean success;
    private String message;
    private String errorCode;
    private Enrollment enrollment;
    private List<String> nextSteps;
    private List<String> suggestedActions;
}
