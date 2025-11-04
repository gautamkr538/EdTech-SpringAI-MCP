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
public class ProgressReportResponse {
    private boolean success;
    private String message;
    private List<Enrollment> enrollments;
    private Integer totalCourses;
    private Double averageProgress;
}
