package com.work.springmcp.domain.course.tools;

import com.work.springmcp.domain.course.entity.Course;
import com.work.springmcp.domain.course.entity.Enrollment;
import com.work.springmcp.domain.course.service.CourseService;
import com.work.springmcp.domain.course.service.EnrollmentService;
import com.work.springmcp.exception.CourseFullException;
import com.work.springmcp.exception.CourseNotFoundException;
import com.work.springmcp.exception.DuplicateEnrollmentException;
import com.work.springmcp.shared.dto.CourseDetailResponse;
import com.work.springmcp.shared.dto.CourseListResponse;
import com.work.springmcp.shared.dto.EnrollmentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@Slf4j
public class CourseManagementTools {

    @Autowired
    private CourseService courseService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Tool(description = """
        Get all courses with optional filtering by category and difficulty level.
        Category options: PROGRAMMING, DATA_SCIENCE, WEB_DEVELOPMENT, MOBILE_DEVELOPMENT, etc.
        Difficulty options: BEGINNER, INTERMEDIATE, ADVANCED.
        """)
    public CourseListResponse getCourses(
            @ToolParam(description = "Optional: Category filter") String category,
            @ToolParam(description = "Optional: Difficulty level") String difficulty) {

        try {
            List<Course> courses = courseService.findCourses(category, difficulty);

            return CourseListResponse.builder()
                    .success(true)
                    .courses(courses)
                    .totalCount(courses.size())
                    .categories(courseService.getAllCategories())
                    .message("Found " + courses.size() + " courses")
                    .build();

        } catch (Exception e) {
            log.error("Error fetching courses", e);
            return CourseListResponse.builder()
                    .success(false)
                    .message("Error fetching courses: " + e.getMessage())
                    .build();
        }
    }

    @Tool(description = "Get detailed information about a specific course")
    public CourseDetailResponse getCourseDetails(
            @ToolParam(description = "Course ID") Long courseId) {

        try {
            Course course = courseService.findById(courseId);
            Integer enrollmentCount = enrollmentService.getEnrollmentCount(courseId);

            return CourseDetailResponse.builder()
                    .success(true)
                    .course(course)
                    .enrollmentCount(enrollmentCount)
                    .message("Course details retrieved successfully")
                    .build();

        } catch (CourseNotFoundException e) {
            return CourseDetailResponse.builder()
                    .success(false)
                    .message(e.getMessage())
                    .errorCode("COURSE_NOT_FOUND")
                    .build();
        }
    }

    @Tool(description = """
        Enroll a student in a course.
        Validates course capacity and checks for duplicate enrollment.
        """)
    public EnrollmentResponse enrollStudent(
            @ToolParam(description = "Student ID") Long studentId,
            @ToolParam(description = "Course ID") Long courseId) {

        try {
            Enrollment enrollment = enrollmentService.enroll(studentId, courseId);
            Course course = courseService.findById(courseId);

            return EnrollmentResponse.builder()
                    .success(true)
                    .message(String.format(
                            "Successfully enrolled in %s! Classes start on %s.",
                            course.getName(),
                            enrollment.getStartDate()
                    ))
                    .enrollment(enrollment)
                    .nextSteps(Arrays.asList(
                            "Review course syllabus",
                            "Join course discussion forum",
                            "Complete pre-assessment"
                    ))
                    .build();

        } catch (DuplicateEnrollmentException e) {
            return EnrollmentResponse.builder()
                    .success(false)
                    .message(e.getMessage())
                    .errorCode("DUPLICATE_ENROLLMENT")
                    .suggestedActions(Arrays.asList(
                            "View current enrollment",
                            "Check progress"
                    ))
                    .build();

        } catch (CourseFullException e) {
            return EnrollmentResponse.builder()
                    .success(false)
                    .message(e.getMessage())
                    .errorCode("COURSE_FULL")
                    .suggestedActions(Arrays.asList(
                            "Join waitlist",
                            "Choose alternative course"
                    ))
                    .build();
        }
    }

    @Tool(description = "Get student's enrolled courses")
    public List<Enrollment> getStudentEnrollments(
            @ToolParam(description = "Student ID") Long studentId) {

        return enrollmentService.getEnrollmentsByStudent(studentId);
    }
}