package com.work.springmcp.config;

import com.work.springmcp.domain.student.tools.StudentManagementTools;
import com.work.springmcp.domain.course.tools.CourseManagementTools;
import com.work.springmcp.domain.progress.tools.ProgressTools;
import com.work.springmcp.domain.assessment.tools.AssessmentTools;
import com.work.springmcp.domain.doubt.tools.DoubtResolutionTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiToolRegistrationConfig {

    @Bean
    public ChatClient chatClient(
            ChatClient.Builder chatClientBuilder,
            StudentManagementTools studentManagementTools,
            CourseManagementTools courseManagementTools,
            ProgressTools progressTools,
            AssessmentTools assessmentTools,
            DoubtResolutionTools doubtResolutionTools
    ) {
        return chatClientBuilder
                .defaultTools(
                        studentManagementTools,
                        courseManagementTools,
                        progressTools,
                        assessmentTools,
                        doubtResolutionTools
                )
                .build();
    }
}