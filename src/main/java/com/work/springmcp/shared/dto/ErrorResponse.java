package com.work.springmcp.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private boolean success;
    private String message;
    private String errorCode;
    private List<String> suggestedActions;
    private Map<String, Object> context;

    // Helper methods
    public static ErrorResponse of(String message, String errorCode) {
        return ErrorResponse.builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .build();
    }

    public static ErrorResponse withSuggestions(
            String message,
            String errorCode,
            List<String> suggestions) {
        return ErrorResponse.builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .suggestedActions(suggestions)
                .build();
    }

    public static ErrorResponse notFound(String resourceType, String resourceId) {
        return ErrorResponse.builder()
                .success(false)
                .message(String.format("%s with ID %s not found", resourceType, resourceId))
                .errorCode("NOT_FOUND")
                .suggestedActions(List.of(
                        "Verify the ID",
                        "Search by name instead",
                        "Create new record if needed"
                ))
                .build();
    }

    public static ErrorResponse validationError(String message, List<String> suggestions) {
        return ErrorResponse.builder()
                .success(false)
                .message(message)
                .errorCode("VALIDATION_FAILED")
                .suggestedActions(suggestions)
                .build();
    }
}