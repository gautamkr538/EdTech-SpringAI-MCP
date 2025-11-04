package com.work.springmcp.shared.handler;

import com.work.springmcp.shared.dto.ValidationErrorResponse;
import org.springframework.stereotype.Component;

import jakarta.validation.ConstraintViolation;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class ConversationalValidationHandler {

    /**
     * Builds validation error response from constraint violations
     * Using wildcards to handle any type of violation
     */
    public ValidationErrorResponse buildValidationErrorResponse(
            Set<? extends ConstraintViolation<?>> violations) {

        Map<String, List<String>> fieldErrors = new HashMap<>();
        List<String> requiredFields = new ArrayList<>();

        for (ConstraintViolation<?> violation : violations) {
            String field = violation.getPropertyPath().toString();
            String message = violation.getMessage();

            fieldErrors.computeIfAbsent(field, k -> new ArrayList<>()).add(message);

            if (message.contains("required") || message.contains("must not be null")) {
                requiredFields.add(field);
            }
        }

        String conversationalMessage = buildMessage(requiredFields, fieldErrors);

        return ValidationErrorResponse.builder()
                .success(false)
                .message(conversationalMessage)
                .requiredFields(requiredFields)
                .optionalFields(Arrays.asList(
                        "phoneNumber",
                        "address",
                        "guardianName",
                        "previousSchool"
                ))
                .fieldErrors(fieldErrors)
                .build();
    }

    /**
     * Builds a detailed validation response with all error information
     */
    public ValidationErrorResponse buildDetailedValidationErrorResponse(Set<? extends ConstraintViolation<?>> violations, String entityType) {

        Map<String, List<String>> fieldErrors = new HashMap<>();
        List<String> requiredFields = new ArrayList<>();
        List<String> formatErrors = new ArrayList<>();

        for (ConstraintViolation<?> violation : violations) {
            String field = violation.getPropertyPath().toString();
            String message = violation.getMessage();

            fieldErrors.computeIfAbsent(field, k -> new ArrayList<>()).add(message);

            if (message.contains("required") || message.contains("must not be null")) {
                requiredFields.add(formatFieldName(field));
            } else {
                formatErrors.add(message);
            }
        }

        String conversationalMessage = buildDetailedMessage(
                entityType,
                requiredFields,
                formatErrors,
                fieldErrors
        );

        return ValidationErrorResponse.builder()
                .success(false)
                .message(conversationalMessage)
                .requiredFields(requiredFields)
                .optionalFields(Arrays.asList(
                        "phoneNumber",
                        "address",
                        "guardianName",
                        "previousSchool"
                ))
                .fieldErrors(fieldErrors)
                .build();
    }

    private String buildMessage(List<String> requiredFields,
                                Map<String, List<String>> fieldErrors) {
        StringBuilder message = new StringBuilder();
        message.append("I need some information to proceed.\n\n");

        if (!requiredFields.isEmpty()) {
            message.append("**Required fields:**\n");
            for (String field : requiredFields) {
                message.append("• ").append(formatFieldName(field));
                if (fieldErrors.containsKey(field)) {
                    message.append(" - ").append(fieldErrors.get(field).get(0));
                }
                message.append("\n");
            }
        }

        return message.toString();
    }

    private String buildDetailedMessage(String entityType,
                                        List<String> requiredFields,
                                        List<String> formatErrors,
                                        Map<String, List<String>> fieldErrors) {
        StringBuilder message = new StringBuilder();
        message.append("To create a ").append(entityType.toLowerCase())
                .append(", I need the following information:\n\n");

        if (!requiredFields.isEmpty()) {
            message.append("**Required fields you must provide:**\n");
            for (String field : requiredFields) {
                message.append("• ").append(field).append("\n");
            }
        }

        if (!formatErrors.isEmpty()) {
            message.append("\n**Format issues to fix:**\n");
            for (String error : formatErrors) {
                message.append("• ").append(error).append("\n");
            }
        }

        message.append("\n**Optional fields** (you can provide if available):\n");
        message.append("• Phone number\n");
        message.append("• Address\n");
        message.append("• Guardian name\n");
        message.append("• Previous school\n");

        return message.toString();
    }

    private String formatFieldName(String field) {
        // Convert camelCase to readable format
        return field.replaceAll("([A-Z])", " $1")
                .toLowerCase()
                .trim();
    }
}