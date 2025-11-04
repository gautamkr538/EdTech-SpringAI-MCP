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
public class ValidationErrorResponse {
    private boolean success;
    private String message;
    private String errorCode;
    private List<String> requiredFields;
    private List<String> optionalFields;
    private Map<String, List<String>> fieldErrors;

    public static ValidationErrorResponse withDefaults() {
        return ValidationErrorResponse.builder()
                .success(false)
                .errorCode("VALIDATION_FAILED")
                .build();
    }
}