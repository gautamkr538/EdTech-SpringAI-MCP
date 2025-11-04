package com.work.springmcp.shared.dto;

import com.work.springmcp.domain.course.entity.Course;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseListResponse {
    private boolean success;
    private String message;
    private List<Course> courses;
    private Integer totalCount;
    private List<String> categories;
}
