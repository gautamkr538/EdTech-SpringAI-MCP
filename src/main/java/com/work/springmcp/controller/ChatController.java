package com.work.springmcp.controller;

import com.work.springmcp.ai.ai.EdTechIntelligentAgent;
import com.work.springmcp.shared.dto.AgentResponse;
import com.work.springmcp.shared.dto.ChatRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@Slf4j
public class ChatController {

    @Autowired
    private EdTechIntelligentAgent agent;

    @PostMapping
    public ResponseEntity<AgentResponse> chat(
            @RequestHeader("X-Session-ID") String sessionId,
            @RequestHeader("X-Student-ID") Long studentId,
            @RequestBody ChatRequest request) {

        log.info("Received chat request from student {}: {}", studentId, request.getMessage());

        AgentResponse response = agent.chat(sessionId, studentId, request.getMessage());

        return ResponseEntity.ok(response);
    }
}
