package com.work.springmcp.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoubtResolutionResponse {
    private boolean success;
    private String message;
    private String question;
    private String answer;
}
