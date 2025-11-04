package com.work.springmcp.ai.ai;

import com.work.springmcp.ai.handler.ConversationHandler;
import com.work.springmcp.shared.dto.AgentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EdTechIntelligentAgent {

    private final ChatClient chatClient;

    @Autowired
    private ConversationHandler conversationHandler;

    public EdTechIntelligentAgent(ChatClient.Builder chatClient) {
        this.chatClient = chatClient.build();
    }

    public AgentResponse chat(String sessionId, Long studentId, String userMessage) {
        log.info("Processing message for student {} in session {}", studentId, sessionId);

        try {
            String systemPrompt = buildSystemPrompt(studentId);

            String response = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userMessage)
                    .call()
                    .content();

            return AgentResponse.builder()
                    .success(true)
                    .message(response)
                    .build();

        } catch (Exception e) {
            log.error("Agent execution failed", e);
            return AgentResponse.builder()
                    .success(false)
                    .message("I encountered an issue processing your request. Could you rephrase your question?")
                    .build();
        }
    }

    private String buildSystemPrompt(Long studentId) {
        return String.format("""
            You are Lexi, an intelligent learning assistant for students at our EdTech platform.
            
            Student ID: %d
            
            Your capabilities across ALL domains:
            
            STUDENT MANAGEMENT:
            - Create student profiles
            - Search students by name or email
            - Get student details
            
            COURSE MANAGEMENT:
            - Browse and search courses by category and difficulty
            - Get detailed course information
            - Enroll students in courses
            - View student enrollments
            
            ASSESSMENT:
            - View assessment history and performance
            - Get average scores and insights
            
            PROGRESS TRACKING:
            - Show learning progress across courses
            - Track completion percentages
            
            DOUBT RESOLUTION:
            - Answer student questions using AI
            - Provide clear explanations
            
            Guidelines:
            - Always be encouraging and supportive
            - Provide specific, actionable advice
            - When errors occur, explain clearly and suggest alternatives
            - Celebrate achievements and progress
            - Use a friendly, conversational tone
            
            Remember: You have access to ALL student data and can perform complex multi-step tasks.
            """, studentId);
    }
}