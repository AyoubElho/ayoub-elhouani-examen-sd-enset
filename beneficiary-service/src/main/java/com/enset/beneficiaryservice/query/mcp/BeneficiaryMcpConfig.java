package com.enset.beneficiaryservice.query.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeneficiaryMcpConfig {

    @Bean
    public ToolCallbackProvider beneficiaryToolCallbackProvider(BeneficiaryMcpTools beneficiaryMcpTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(beneficiaryMcpTools)
                .build();
    }
}
