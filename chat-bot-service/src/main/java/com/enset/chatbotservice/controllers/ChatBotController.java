package com.enset.chatbotservice.controllers;

import com.enset.chatbotservice.agents.BankAiAgent;
import com.enset.chatbotservice.dtos.ChatRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
@RequiredArgsConstructor
public class ChatBotController {

    private final BankAiAgent bankAiAgent;

    @GetMapping("/chat")
    public ResponseEntity<Map<String, String>> chatGet(@RequestParam String message) {
        return ResponseEntity.ok(Map.of("response", bankAiAgent.ask(message)));
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chatPost(@RequestBody ChatRequestDTO request) {
        return ResponseEntity.ok(Map.of("response", bankAiAgent.ask(request.getMessage())));
    }
}
