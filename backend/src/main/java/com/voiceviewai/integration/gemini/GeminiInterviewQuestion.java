package com.voiceviewai.integration.gemini;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class GeminiInterviewQuestion {

    private final String questionText;
    private final String topic;
    private final String difficulty;
}
