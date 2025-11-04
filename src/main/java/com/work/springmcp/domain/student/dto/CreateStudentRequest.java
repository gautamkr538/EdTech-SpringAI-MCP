package com.work.springmcp.domain.student.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import lombok.Data;

import java.time.LocalDate;
import java.util.Optional;

@Data
public class CreateStudentRequest {

    @NotBlank
    private String name;

    @Email
    private String email;

    @Past
    private LocalDate dateOfBirth;

    private Optional<String> phoneNumber = Optional.empty();
    private Optional<String> address = Optional.empty();
    private Optional<String> guardianName = Optional.empty();
    private Optional<String> previousSchool = Optional.empty();
}
