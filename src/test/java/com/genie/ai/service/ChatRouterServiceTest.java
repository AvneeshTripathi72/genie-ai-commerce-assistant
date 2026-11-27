package com.genie.ai.service;

import com.genie.ai.dto.ChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatRouterServiceTest {

    @Mock
    private ProductSearchService productSearchService;

    @Mock
    private GeminiService geminiService;

    private ChatRouterService chatRouterService;

    @BeforeEach
    void setUp() {
        chatRouterService = new ChatRouterService(productSearchService, geminiService);
    }

    @Test
    void routeWebSocketMessage_routesEcommerceQueryToCatalog() {
        when(productSearchService.isEcommerceQuery("tv under 30000")).thenReturn(true);
        when(productSearchService.handleQuery("tv under 30000"))
                .thenReturn("Here are some Televisions under ₹30000.0: || Samsung (₹29990.0)");

        String result = chatRouterService.routeWebSocketMessage("tv under 30000");

        assertEquals("Here are some Televisions under ₹30000.0: || Samsung (₹29990.0)", result);
        verifyNoInteractions(geminiService);
    }

    @Test
    void routeWebSocketMessage_routesGeneralQueryToGemini() {
        when(productSearchService.isEcommerceQuery("Tell me a joke")).thenReturn(false);
        when(geminiService.generateRawResponse("Tell me a joke")).thenReturn("{\"candidates\":[]}");

        String result = chatRouterService.routeWebSocketMessage("Tell me a joke");

        assertEquals("{\"candidates\":[]}", result);
        verify(geminiService).generateRawResponse("Tell me a joke");
    }

    @Test
    void routeChatMessage_returnsStructuredResponses() {
        when(productSearchService.isEcommerceQuery("fridge under 25000")).thenReturn(true);
        when(productSearchService.handleQuery("fridge under 25000")).thenReturn("No Refrigerator found under ₹25000.0");

        ChatResponse dbResponse = chatRouterService.routeChatMessage("fridge under 25000");
        assertEquals(ChatRouterService.SOURCE_DATABASE, dbResponse.getSource());
        assertEquals("No Refrigerator found under ₹25000.0", dbResponse.getReply());

        when(productSearchService.isEcommerceQuery("What is Java?")).thenReturn(false);
        when(geminiService.generateTextResponse("What is Java?")).thenReturn("Java is a programming language.");

        ChatResponse aiResponse = chatRouterService.routeChatMessage("What is Java?");
        assertEquals(ChatRouterService.SOURCE_GEMINI, aiResponse.getSource());
        assertEquals("Java is a programming language.", aiResponse.getReply());
    }
}
