package com.work.springmcp.domain.student.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.work.springmcp.domain.student.dto.CreateStudentRequest;
import com.work.springmcp.domain.student.dto.StudentCreationResponse;
import com.work.springmcp.domain.student.dto.StudentDetailResponse;
import com.work.springmcp.domain.student.dto.StudentSearchResponse;
import com.work.springmcp.domain.student.entity.Student;
import com.work.springmcp.domain.student.service.StudentService;
import com.work.springmcp.exception.DuplicateStudentException;
import com.work.springmcp.exception.StudentNotFoundException;
import com.work.springmcp.shared.dto.ErrorResponse;
import com.work.springmcp.shared.handler.ConversationalValidationHandler;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Component
@Slf4j
public class StudentManagementTools {

    @Autowired
    private StudentService studentService;

    @Autowired
    private Validator validator;

    @Autowired
    private ConversationalValidationHandler validationHandler;

    @Autowired
    private ObjectMapper objectMapper;

    @Tool(description = """
        Create a new student in the EdTech platform.
        REQUIRED fields: name (full name), email (valid email), dateOfBirth (YYYY-MM-DD format).
        OPTIONAL fields: phoneNumber, address, guardianName, previousSchool.
        If required fields are missing, inform the user what is needed.
        Takes JSON input with student information.
        """)
    public Object createStudent(
            @ToolParam(description = "Student information as JSON string (name, email, dateOfBirth required)")
            String studentDataJson) {

        try {
            log.debug("Creating student with data: {}", studentDataJson);

            // Parse JSON to object
            CreateStudentRequest request = objectMapper.readValue(
                    studentDataJson,
                    CreateStudentRequest.class
            );

            // Validate using Jakarta validation
            Set<ConstraintViolation<CreateStudentRequest>> violations =
                    validator.validate(request);

            if (!violations.isEmpty()) {
                log.warn("Validation failed for student creation with {} violations",
                        violations.size());

                // Cast to wildcard type for handler method
                return validationHandler.buildValidationErrorResponse((Set<? extends ConstraintViolation<?>>) (Set<?>) violations);
            }

            // Create student in database
            Student student = studentService.createStudent(request);
            log.info("Student created successfully with ID: {}", student.getId());

            return StudentCreationResponse.builder()
                    .success(true)
                    .message("Student created successfully! Student ID: " + student.getId())
                    .student(student)
                    .nextSteps(Arrays.asList(
                            "Enroll student in courses",
                            "Set learning goals",
                            "Explore course catalog"
                    ))
                    .build();

        } catch (DuplicateStudentException e) {
            log.warn("Duplicate student exception: {}", e.getMessage());
            return ErrorResponse.builder()
                    .success(false)
                    .message(e.getUserMessage())
                    .errorCode(e.getErrorCode())
                    .suggestedActions(Arrays.asList(
                            "View existing student record",
                            "Update existing student",
                            "Use different email address"
                    ))
                    .build();

        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            log.error("Invalid JSON format for student data", e);
            return ErrorResponse.builder()
                    .success(false)
                    .message("Invalid JSON format. Please provide valid student data as JSON.")
                    .errorCode("INVALID_JSON_FORMAT")
                    .suggestedActions(Arrays.asList(
                            "Verify JSON syntax",
                            "Ensure all required fields are present",
                            "Check field data types"
                    ))
                    .build();

        } catch (Exception e) {
            log.error("Error creating student", e);
            return ErrorResponse.builder()
                    .success(false)
                    .message("Failed to create student: " + e.getMessage())
                    .errorCode("CREATION_FAILED")
                    .suggestedActions(Arrays.asList(
                            "Try again with correct information",
                            "Contact support if problem persists"
                    ))
                    .build();
        }
    }

    @Tool(description = "Get detailed information about a specific student by ID")
    public Object getStudent(
            @ToolParam(description = "Student ID (numeric value)") Long studentId) {

        try {
            log.debug("Fetching student with ID: {}", studentId);

            // Fetch student from database
            Student student = studentService.findById(studentId);
            log.info("Student retrieved successfully with ID: {}", studentId);

            return StudentDetailResponse.builder()
                    .success(true)
                    .student(student)
                    .message("Student details retrieved successfully")
                    .build();

        } catch (StudentNotFoundException e) {
            log.warn("Student not found with ID: {}", studentId);
            return ErrorResponse.builder()
                    .success(false)
                    .message(e.getUserMessage())
                    .errorCode(e.getErrorCode())
                    .suggestedActions(Arrays.asList(
                            "Search by student name",
                            "Verify the student ID",
                            "Create a new student record"
                    ))
                    .build();

        } catch (Exception e) {
            log.error("Error fetching student", e);
            return ErrorResponse.builder()
                    .success(false)
                    .message("Error retrieving student details: " + e.getMessage())
                    .errorCode("RETRIEVAL_FAILED")
                    .suggestedActions(Arrays.asList(
                            "Verify the student ID",
                            "Try again later"
                    ))
                    .build();
        }
    }

    @Tool(description = "Search for students by name or email - useful for finding existing records")
    public Object searchStudents(
            @ToolParam(description = "Search term (student name or email address)") String searchTerm) {

        try {
            if (searchTerm == null || searchTerm.trim().isEmpty()) {
                return ErrorResponse.builder()
                        .success(false)
                        .message("Search term cannot be empty. Please provide a student name or email.")
                        .errorCode("EMPTY_SEARCH_TERM")
                        .suggestedActions(Arrays.asList(
                                "Provide a student name",
                                "Provide an email address"
                        ))
                        .build();
            }

            log.debug("Searching students with term: {}", searchTerm);

            List<Student> results = studentService.searchStudents(searchTerm);
            log.info("Found {} students matching search term: {}", results.size(), searchTerm);

            if (results.isEmpty()) {
                return ErrorResponse.builder()
                        .success(false)
                        .message("No students found matching '" + searchTerm + "'. " +
                                "Would you like to create a new student?")
                        .errorCode("NO_RESULTS_FOUND")
                        .suggestedActions(Arrays.asList(
                                "Try different search term",
                                "Create a new student record"
                        ))
                        .build();
            }

            return StudentSearchResponse.builder()
                    .success(true)
                    .message("Found " + results.size() + " student(s)")
                    .students(results)
                    .totalCount(results.size())
                    .build();

        } catch (Exception e) {
            log.error("Error searching students", e);
            return ErrorResponse.builder()
                    .success(false)
                    .message("Error searching students: " + e.getMessage())
                    .errorCode("SEARCH_FAILED")
                    .build();
        }
    }
}