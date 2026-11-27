package com.genie.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for the Google Gemini API client.
 */
@Configuration
@ConfigurationProperties(prefix = "gemini.api")
public class GeminiProperties {

    private String key = "";
    private String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";
    private int connectTimeoutMs = 5000;
    private int readTimeoutMs = 30000;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public int getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public void setConnectTimeoutMs(int connectTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
    }

    public int getReadTimeoutMs() {
        return readTimeoutMs;
    }

    public void setReadTimeoutMs(int readTimeoutMs) {
        this.readTimeoutMs = readTimeoutMs;
    }
}
