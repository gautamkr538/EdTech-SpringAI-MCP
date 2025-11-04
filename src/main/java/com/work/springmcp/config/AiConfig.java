package com.work.springmcp.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import io.modelcontextprotocol.spec.McpClientTransport;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public McpClientTransport mcpClientTransport() {
        return HttpClientSseClientTransport.builder("http://localhost:8081")
                .sseEndpoint("/mcp/openai")
                .objectMapper(new ObjectMapper())
                .build();
    }

    @Bean
    public McpSyncClient mcpClient(McpClientTransport mcpClientTransport) {
        return McpClient.sync(mcpClientTransport).build();
    }
}