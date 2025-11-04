package com.work.springmcp.domain.course.service;

import com.work.springmcp.domain.course.entity.Course;
import com.work.springmcp.domain.course.entity.Enrollment;
import com.work.springmcp.domain.course.entity.EnrollmentStatus;
import com.work.springmcp.domain.course.repository.EnrollmentRepository;
import com.work.springmcp.domain.student.entity.Student;
import com.work.springmcp.domain.student.service.StudentService;
import com.work.springmcp.exception.CourseFullException;
import com.work.springmcp.exception.DuplicateEnrollmentException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@Slf4j
public class EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private CourseService courseService;

    @Autowired
    private StudentService studentService;

    public Enrollment enroll(Long studentId, Long courseId) {
        log.info("Enrolling student {} in course {}", studentId, courseId);

        // Validate student and course exist
        Student student = studentService.findById(studentId);
        Course course = courseService.findById(courseId);

        // Check if already enrolled
        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new DuplicateEnrollmentException(
                "Student is already enrolled in this course. " +
                "Would you like to view their progress instead?"
            );
        }

        // Check course capacity
        Integer enrolledCount = enrollmentRepository.countActiveByCourseId(courseId);
        if (course.getMaxStudents() != null && enrolledCount >= course.getMaxStudents()) {
            throw new CourseFullException(
                courseId,
                "This course is currently full. " +
                "I can add the student to the waitlist instead."
            );
        }

        // Create enrollment
        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .status(EnrollmentStatus.ACTIVE)
                .startDate(LocalDate.now())
                .expectedEndDate(LocalDate.now().plusDays(course.getDurationHours() / 2))
                .progressPercentage(0)
                .build();

        // Update course enrolled count
        course.setEnrolledCount((course.getEnrolledCount() == null ? 0 : course.getEnrolledCount()) + 1);

        Enrollment saved = enrollmentRepository.save(enrollment);
        log.info("Enrollment created successfully with ID: {}", saved.getId());
        return saved;
    }

    public List<Enrollment> getEnrollmentsByStudent(Long studentId) {
        return enrollmentRepository.findByStudentIdAndStatus(studentId, EnrollmentStatus.ACTIVE);
    }

    public Integer getEnrollmentCount(Long courseId) {
        return enrollmentRepository.countActiveByCourseId(courseId);
    }
}
