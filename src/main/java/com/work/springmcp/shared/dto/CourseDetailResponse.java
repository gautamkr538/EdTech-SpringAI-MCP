package com.work.springmcp.shared.dto;

import com.work.springmcp.domain.course.entity.Course;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseDetailResponse {
    private boolean success;
    private String message;
    private String errorCode;
    private Course course;
    private Integer enrollmentCount;
}
