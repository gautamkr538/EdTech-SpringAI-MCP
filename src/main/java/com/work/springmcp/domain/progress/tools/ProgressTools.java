package com.work.springmcp.domain.progress.tools;

import com.work.springmcp.domain.course.entity.Enrollment;
import com.work.springmcp.domain.course.service.EnrollmentService;
import com.work.springmcp.shared.dto.ProgressReportResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class ProgressTools {

    @Autowired
    private EnrollmentService enrollmentService;

    @Tool(description = """
        Get student's learning progress across all enrolled courses.
        Shows completion percentage, active courses, and overall status.
        """)
    public ProgressReportResponse getProgressReport(
            @ToolParam(description = "Student ID") Long studentId) {

        try {
            List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(studentId);

            int totalCourses = enrollments.size();
            double avgProgress = enrollments.stream()
                    .mapToInt(e -> e.getProgressPercentage() != null ? e.getProgressPercentage() : 0)
                    .average()
                    .orElse(0.0);

            return ProgressReportResponse.builder()
                    .success(true)
                    .enrollments(enrollments)
                    .totalCourses(totalCourses)
                    .averageProgress(avgProgress)
                    .message("Progress report generated successfully")
                    .build();

        } catch (Exception e) {
            log.error("Error generating progress report", e);
            return ProgressReportResponse.builder()
                    .success(false)
                    .message("Error generating progress report: " + e.getMessage())
                    .build();
        }
    }
}