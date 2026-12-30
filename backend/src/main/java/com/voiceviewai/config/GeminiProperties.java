package com.voiceviewai.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.gemini")
public class GeminiProperties {

    /**
     * Google Gemini API key read strictly from GEMINI_API_KEY environment variable.
     */
    private String apiKey;

    /**
     * Supported Gemini model name (e.g., gemini-3.5-flash-lite).
     */
    private String model = "gemini-3.5-flash-lite";

    /**
     * Gemini REST API base URL.
     */
    private String baseUrl = "https://generativelanguage.googleapis.com/v1beta";
}
