package com.voiceviewai.integration.gemini;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class GeminiInterviewReportResult {

    private final int overallScore;
    private final String technicalKnowledgeAssessment;
    private final String answerQualitySummary;
    private final List<String> strengths;
    private final List<String> weaknesses;
    private final List<String> areasForImprovement;
    private final List<String> recommendedTopics;
    private final List<String> personalizedSuggestions;
    private final String overallSummary;
}
