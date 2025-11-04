package com.work.springmcp.domain.doubt.tools;

import com.work.springmcp.shared.dto.DoubtResolutionResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DoubtResolutionTools {

    @Tool(description = """
        Ask a question or doubt and get an answer. (AI response is orchestrated by the main agent layer.)
        Provide course context if available for better responses.
        """)
    public DoubtResolutionResponse resolveDoubt(
            @ToolParam(description = "Student ID") Long studentId,
            @ToolParam(description = "Optional: Course ID") Long courseId,
            @ToolParam(description = "The question or doubt") String doubt) {
        return DoubtResolutionResponse.builder()
                .success(true)
                .question(doubt)
                .answer("This is a placeholder. The LLM agent will generate a proper answer.")
                .message("Doubt resolution is handled by the main agent orchestration.")
                .build();
    }
}