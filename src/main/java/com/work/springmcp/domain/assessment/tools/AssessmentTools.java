package com.work.springmcp.domain.assessment.tools;

import com.work.springmcp.domain.assessment.entity.Assessment;
import com.work.springmcp.domain.assessment.service.AssessmentService;
import com.work.springmcp.shared.dto.AssessmentAnalysisResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class AssessmentTools {

    @Autowired
    private AssessmentService assessmentService;

    @Tool(description = """
        Get student's assessment history with performance insights.
        Optionally filter by course ID.
        """)
    public AssessmentAnalysisResponse getAssessmentHistory(
            @ToolParam(description = "Student ID") Long studentId,
            @ToolParam(description = "Optional: Course ID") Long courseId) {

        try {
            List<Assessment> assessments;

            if (courseId != null) {
                assessments = assessmentService.getAssessmentsByStudentAndCourse(studentId, courseId);
            } else {
                assessments = assessmentService.getAssessmentsByStudent(studentId);
            }

            Double avgScore = assessmentService.getAverageScore(studentId);

            return AssessmentAnalysisResponse.builder()
                    .success(true)
                    .assessments(assessments)
                    .averageScore(avgScore)
                    .totalAssessments(assessments.size())
                    .message("Assessment history retrieved successfully")
                    .build();

        } catch (Exception e) {
            log.error("Error fetching assessment history", e);
            return AssessmentAnalysisResponse.builder()
                    .success(false)
                    .message("Error fetching assessment history: " + e.getMessage())
                    .build();
        }
    }
}