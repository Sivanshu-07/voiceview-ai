package com.voiceviewai.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.whisper")
public class WhisperProperties {

    /**
     * OpenAI API key read strictly from OPENAI_API_KEY environment variable.
     */
    private String apiKey;

    /**
     * OpenAI speech-to-text model (default: whisper-1).
     */
    private String model = "whisper-1";

    /**
     * OpenAI API base URL.
     */
    private String baseUrl = "https://api.openai.com/v1";
}
