package com.voiceviewai.service.impl;

import com.voiceviewai.dto.response.HealthResponse;
import com.voiceviewai.service.HealthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class HealthServiceImpl implements HealthService {

    @Value("${spring.application.name:VoiceView AI}")
    private String applicationName;

    @Value("${app.environment:development}")
    private String environment;

    @Override
    public HealthResponse getHealthStatus() {
        return HealthResponse.builder()
                .status("UP")
                .application(applicationName)
                .environment(environment)
                .timestamp(Instant.now())
                .build();
    }
}
