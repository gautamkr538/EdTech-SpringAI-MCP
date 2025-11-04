package com.work.springmcp;

import com.work.springmcp.domain.assessment.tools.AssessmentTools;
import com.work.springmcp.domain.course.tools.CourseManagementTools;
import com.work.springmcp.domain.doubt.tools.DoubtResolutionTools;
import com.work.springmcp.domain.progress.tools.ProgressTools;
import com.work.springmcp.domain.student.tools.StudentManagementTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class EdTechMcpApplication {

    public static void main(String[] args) {
        SpringApplication.run(EdTechMcpApplication.class, args);
    }

    // Register ALL MCP tools from different modules
    @Bean
    public ToolCallbackProvider allEdTechTools(
            StudentManagementTools studentTools,
            CourseManagementTools courseTools,
            AssessmentTools assessmentTools,
            ProgressTools progressTools,
            DoubtResolutionTools doubtTools) {

        return MethodToolCallbackProvider.builder()
                .toolObjects(
                        studentTools,      // Student domain
                        courseTools,       // Course domain
                        assessmentTools,   // Assessment domain
                        progressTools,     // Progress tracking
                        doubtTools         // Doubt resolution
                )
                .build();
    }
}
