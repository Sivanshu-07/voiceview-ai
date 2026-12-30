package com.voiceviewai.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
@AllArgsConstructor
public class HealthResponse {

    private final String status;
    private final String application;
    private final String environment;
    private final Instant timestamp;
}
