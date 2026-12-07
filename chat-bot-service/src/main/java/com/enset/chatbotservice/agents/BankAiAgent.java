package com.enset.chatbotservice.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
public class BankAiAgent {

    private final ChatClient chatClient;

    public BankAiAgent(ChatClient.Builder chatClientBuilder, ToolCallbackProvider toolCallbackProvider) {
        this.chatClient = chatClientBuilder
                .defaultSystem("Tu es un assistant bancaire intelligent. Utilise les outils MCP mis a ta disposition pour consulter les beneficiaires et les virements et repondre avec precision aux questions des clients en francais.")
                .defaultToolCallbacks(toolCallbackProvider)
                .build();
    }

    public String ask(String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}
