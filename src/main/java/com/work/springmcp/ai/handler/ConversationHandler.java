package com.work.springmcp.ai.handler;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ConversationHandler {
    
    private final Map<String, ConversationContext> conversations = new ConcurrentHashMap<>();

    public ConversationContext getOrCreate(String sessionId, Long studentId) {
        return conversations.computeIfAbsent(sessionId, 
            k -> new ConversationContext(sessionId, studentId));
    }

    @Getter
    public static class ConversationContext {
        private final String sessionId;
        private final Long studentId;

        public ConversationContext(String sessionId, Long studentId) {
            this.sessionId = sessionId;
            this.studentId = studentId;
        }

    }
}
