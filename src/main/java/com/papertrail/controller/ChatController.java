package com.papertrail.controller;

import com.papertrail.dto.ApiResponse;
import com.papertrail.dto.ChatRequest;
import com.papertrail.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> chat(@Valid @RequestBody ChatRequest request) {
        String answer = chatService.ask(request);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("answer", answer)));
    }
}
