package com.genie.ai.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * Provides HTTP client beans configured with explicit timeouts.
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder, GeminiProperties geminiProperties) {
        return builder
                .setConnectTimeout(Duration.ofMillis(geminiProperties.getConnectTimeoutMs()))
                .setReadTimeout(Duration.ofMillis(geminiProperties.getReadTimeoutMs()))
                .build();
    }
}
