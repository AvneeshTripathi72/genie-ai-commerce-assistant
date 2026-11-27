package com.genie.ai.service;

import com.genie.ai.config.GeminiProperties;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Client service for interacting with the Google Gemini GenerateContent API.
 */
@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    private final RestTemplate restTemplate;
    private final GeminiProperties geminiProperties;

    public GeminiService(RestTemplate restTemplate, GeminiProperties geminiProperties) {
        this.restTemplate = restTemplate;
        this.geminiProperties = geminiProperties;
    }

    /**
     * Sends a prompt to Gemini and returns the raw JSON response body.
     */
    public String generateRawResponse(String userInput) {
        if (userInput == null || userInput.trim().isEmpty()) {
            return buildErrorJson("Prompt must not be empty");
        }

        String apiKey = geminiProperties.getKey();
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.warn("Gemini API key is not configured");
            return buildErrorJson("Gemini API key is not configured");
        }

        try {
            String payload = buildRequestPayload(userInput);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<String>(payload, headers);
            String url = geminiProperties.getUrl() + "?key=" + apiKey;

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            log.debug("Received response from Gemini with status {}", response.getStatusCode());
            return response.getBody() != null ? response.getBody() : buildErrorJson("Empty response from Gemini API");
        } catch (Exception ex) {
            log.error("Gemini API call failed: {}", ex.getMessage(), ex);
            return buildErrorJson("API call failed");
        }
    }

    /**
     * Sends a prompt to Gemini and extracts the primary text candidate when available.
     */
    public String generateTextResponse(String userInput) {
        String rawResponse = generateRawResponse(userInput);
        return extractTextFromResponse(rawResponse);
    }

    /**
     * Safely extracts {@code candidates[0].content.parts[0].text} from a Gemini API JSON response.
     */
    public String extractTextFromResponse(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return "No response received from Gemini.";
        }
        try {
            JSONObject root = new JSONObject(rawJson);
            if (root.has("error")) {
                Object errorObj = root.get("error");
                if (errorObj instanceof JSONObject) {
                    return "Error: " + ((JSONObject) errorObj).optString("message", errorObj.toString());
                }
                return "Error: " + errorObj.toString();
            }

            JSONArray candidates = root.optJSONArray("candidates");
            if (candidates != null && candidates.length() > 0) {
                JSONObject firstCandidate = candidates.optJSONObject(0);
                if (firstCandidate != null) {
                    JSONObject content = firstCandidate.optJSONObject("content");
                    if (content != null) {
                        JSONArray parts = content.optJSONArray("parts");
                        if (parts != null && parts.length() > 0) {
                            JSONObject firstPart = parts.optJSONObject(0);
                            if (firstPart != null && firstPart.has("text")) {
                                return firstPart.getString("text");
                            }
                        }
                    }
                }
            }
            return rawJson;
        } catch (JSONException ex) {
            log.debug("Response is not structured Gemini JSON, returning raw text");
            return rawJson;
        }
    }

    String buildRequestPayload(String userInput) {
        JSONObject part = new JSONObject().put("text", userInput);
        JSONArray parts = new JSONArray().put(part);
        JSONObject content = new JSONObject().put("parts", parts);
        JSONArray contents = new JSONArray().put(content);
        return new JSONObject().put("contents", contents).toString();
    }

    private String buildErrorJson(String message) {
        return new JSONObject().put("error", message).toString();
    }
}
