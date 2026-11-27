package com.genie.ai.service;

import com.genie.ai.config.GeminiProperties;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GeminiServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private GeminiProperties geminiProperties;
    private GeminiService geminiService;

    @BeforeEach
    void setUp() {
        geminiProperties = new GeminiProperties();
        geminiProperties.setKey("test-api-key");
        geminiProperties.setUrl("https://example.com/gemini");
        geminiService = new GeminiService(restTemplate, geminiProperties);
    }

    @Test
    void buildRequestPayload_safelyEscapesSpecialCharacters() throws Exception {
        String payload = geminiService.buildRequestPayload("Hello \"world\"\nLine 2");
        JSONObject parsed = new JSONObject(payload);

        String text = parsed.getJSONArray("contents")
                .getJSONObject(0)
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text");

        assertEquals("Hello \"world\"\nLine 2", text);
    }

    @Test
    void generateRawResponse_returnsErrorWhenApiKeyMissing() {
        geminiProperties.setKey("");

        String result = geminiService.generateRawResponse("Explain Spring Boot");

        assertTrue(result.contains("Gemini API key is not configured"));
        verifyNoInteractions(restTemplate);
    }

    @Test
    void generateRawResponse_callsGeminiEndpointAndReturnsBody() {
        String geminiJson = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Spring Boot simplifies Java.\"}]}}]}";
        when(restTemplate.exchange(
                eq("https://example.com/gemini?key=test-api-key"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)))
                .thenReturn(new ResponseEntity<String>(geminiJson, HttpStatus.OK));

        String raw = geminiService.generateRawResponse("What is Spring Boot?");
        String extracted = geminiService.extractTextFromResponse(raw);

        assertEquals(geminiJson, raw);
        assertEquals("Spring Boot simplifies Java.", extracted);
    }
}
