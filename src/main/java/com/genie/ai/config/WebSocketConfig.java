package com.genie.ai.config;

import com.genie.ai.controller.GeminiWebSocketHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * Registers the WebSocket chat endpoint.
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final GeminiWebSocketHandler geminiWebSocketHandler;
    private final String[] allowedOrigins;

    public WebSocketConfig(
            GeminiWebSocketHandler geminiWebSocketHandler,
            @Value("${app.websocket.allowed-origins:*}") String[] allowedOrigins) {
        this.geminiWebSocketHandler = geminiWebSocketHandler;
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(geminiWebSocketHandler, "/chat")
                .setAllowedOrigins(allowedOrigins);
    }
}
