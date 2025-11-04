package com.work.springmcp.domain.student.service;


import com.work.springmcp.domain.student.dto.CreateStudentRequest;
import com.work.springmcp.domain.student.entity.Student;
import com.work.springmcp.domain.student.entity.StudentStatus;
import com.work.springmcp.domain.student.repository.StudentRepository;
import com.work.springmcp.exception.DuplicateStudentException;
import com.work.springmcp.exception.StudentNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@Slf4j
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    public Student createStudent(CreateStudentRequest request) {
        log.info("Creating student with email: {}", request.getEmail());

        // Validate uniqueness
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateStudentException(
                    "Student with email " + request.getEmail() + " already exists. " +
                            "Would you like to update the existing record instead?"
            );
        }

        Student student = Student.builder()
                .name(request.getName())
                .email(request.getEmail())
                .dateOfBirth(request.getDateOfBirth())
                .phoneNumber(String.valueOf(request.getPhoneNumber()))
                .address(String.valueOf(request.getAddress()))
                .guardianName(String.valueOf(request.getGuardianName()))
                .previousSchool(String.valueOf(request.getPreviousSchool()))
                .status(StudentStatus.ACTIVE)
                .build();

        Student saved = studentRepository.save(student);
        log.info("Student created successfully with ID: {}", saved.getId());
        return saved;
    }

    public Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(
                        id,
                        "I couldn't find a student with ID " + id + ". " +
                                "Would you like to search by name instead?"
                ));
    }

    public List<Student> searchByName(String name) {
        return studentRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Student> searchStudents(String searchTerm) {
        return studentRepository.searchStudents(searchTerm);
    }

    public Student updateStudent(Long id, CreateStudentRequest request) {
        Student student = findById(id);

        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setDateOfBirth(request.getDateOfBirth());
        student.setPhoneNumber(String.valueOf(request.getPhoneNumber()));
        student.setAddress(String.valueOf(request.getAddress()));
        student.setGuardianName(String.valueOf(request.getGuardianName()));
        student.setPreviousSchool(String.valueOf(request.getPreviousSchool()));

        return studentRepository.save(student);
    }
}