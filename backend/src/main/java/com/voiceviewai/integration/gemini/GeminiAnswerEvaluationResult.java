package com.voiceviewai.integration.gemini;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class GeminiAnswerEvaluationResult {

    private final int technicalAccuracyScore;
    private final int relevanceScore;
    private final int completenessScore;
    private final int clarityScore;
    private final int topicUnderstandingScore;
    private final int questionScore;
    private final String feedback;
}
