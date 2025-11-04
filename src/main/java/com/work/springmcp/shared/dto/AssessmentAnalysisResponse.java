package com.work.springmcp.shared.dto;

import com.work.springmcp.domain.assessment.entity.Assessment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentAnalysisResponse {
    private boolean success;
    private String message;
    private List<Assessment> assessments;
    private Double averageScore;
    private Integer totalAssessments;
}
