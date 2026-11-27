package com.genie.ai.service;

import com.genie.ai.dto.ChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Routes incoming chat messages either to the local product catalog or to Gemini AI.
 */
@Service
public class ChatRouterService {

    public static final String SOURCE_DATABASE = "DATABASE";
    public static final String SOURCE_GEMINI = "GEMINI";

    private static final Logger log = LoggerFactory.getLogger(ChatRouterService.class);

    private final ProductSearchService productSearchService;
    private final GeminiService geminiService;

    public ChatRouterService(ProductSearchService productSearchService, GeminiService geminiService) {
        this.productSearchService = productSearchService;
        this.geminiService = geminiService;
    }

    /**
     * Routes a WebSocket chat message, preserving raw Gemini JSON for general AI queries
     * and formatted text for e-commerce catalog queries.
     */
    public String routeWebSocketMessage(String userInput) {
        if (userInput == null || userInput.trim().isEmpty()) {
            return "Please enter a non-empty message.";
        }

        if (productSearchService.isEcommerceQuery(userInput)) {
            log.debug("Routing WebSocket message to product catalog");
            return productSearchService.handleQuery(userInput);
        }

        log.debug("Routing WebSocket message to Gemini AI");
        return geminiService.generateRawResponse(userInput);
    }

    /**
     * Routes an HTTP chat message and returns a structured response with extracted text.
     */
    public ChatResponse routeChatMessage(String userInput) {
        if (userInput == null || userInput.trim().isEmpty()) {
            return new ChatResponse("Please enter a non-empty message.", "VALIDATION");
        }

        if (productSearchService.isEcommerceQuery(userInput)) {
            log.debug("Routing HTTP chat message to product catalog");
            return new ChatResponse(productSearchService.handleQuery(userInput), SOURCE_DATABASE);
        }

        log.debug("Routing HTTP chat message to Gemini AI");
        return new ChatResponse(geminiService.generateTextResponse(userInput), SOURCE_GEMINI);
    }
}
