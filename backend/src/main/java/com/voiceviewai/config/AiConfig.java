package com.voiceviewai.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({GeminiProperties.class, WhisperProperties.class})
public class AiConfig {
}
