package com.enset.virementservice.query.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VirementMcpConfig {

    @Bean
    public ToolCallbackProvider virementToolCallbackProvider(VirementMcpTools virementMcpTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(virementMcpTools)
                .build();
    }
}
