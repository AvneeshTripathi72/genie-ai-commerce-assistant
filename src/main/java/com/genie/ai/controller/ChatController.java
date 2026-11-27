package com.genie.ai.controller;

import com.genie.ai.dto.ChatRequest;
import com.genie.ai.dto.ChatResponse;
import com.genie.ai.service.ChatRouterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint for sending chat queries over HTTP.
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatRouterService chatRouterService;

    public ChatController(ChatRouterService chatRouterService) {
        this.chatRouterService = chatRouterService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@RequestBody(required = false) ChatRequest request) {
        if (request == null || request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ChatResponse("Message field is required.", "VALIDATION"));
        }
        return ResponseEntity.ok(chatRouterService.routeChatMessage(request.getMessage().trim()));
    }
}
