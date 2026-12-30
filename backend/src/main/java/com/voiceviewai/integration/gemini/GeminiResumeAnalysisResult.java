package com.voiceviewai.integration.gemini;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class GeminiResumeAnalysisResult {

    private final int overallScore;
    private final List<String> technicalSkills;
    private final List<String> programmingLanguages;
    private final List<String> frameworks;
    private final String projectsSummary;
    private final String educationSummary;
    private final String experienceSummary;
    private final List<String> strengths;
    private final List<String> weaknesses;
    private final List<String> missingKeywords;
    private final List<String> improvementSuggestions;
}
