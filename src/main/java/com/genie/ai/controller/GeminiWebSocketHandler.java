package com.genie.ai.controller;

import com.genie.ai.service.ChatRouterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;

/**
 * WebSocket handler for real-time chat messages on {@code /chat}.
 */
@Component
public class GeminiWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(GeminiWebSocketHandler.class);

    private final ChatRouterService chatRouterService;

    public GeminiWebSocketHandler(ChatRouterService chatRouterService) {
        this.chatRouterService = chatRouterService;
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        String userInput = message.getPayload().trim();
        log.info("Received WebSocket message from session {}", session.getId());

        String response = chatRouterService.routeWebSocketMessage(userInput);
        session.sendMessage(new TextMessage(response));
    }
}
