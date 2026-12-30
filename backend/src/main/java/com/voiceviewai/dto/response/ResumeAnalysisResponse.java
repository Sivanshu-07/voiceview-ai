package com.voiceviewai.dto.response;

import com.voiceviewai.entity.ResumeAnalysis;
import com.voiceviewai.integration.gemini.GeminiJsonParser;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
public class ResumeAnalysisResponse {

    private final Long id;
    private final Long resumeId;
    private final String originalFilename;
    private final Integer overallScore;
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
    private final Instant analyzedAt;

    public static ResumeAnalysisResponse fromEntity(ResumeAnalysis analysis, GeminiJsonParser parser) {
        return ResumeAnalysisResponse.builder()
                .id(analysis.getId())
                .resumeId(analysis.getResume().getId())
                .originalFilename(analysis.getResume().getOriginalFilename())
                .overallScore(analysis.getOverallScore())
                .technicalSkills(parser.fromJsonList(analysis.getTechnicalSkillsJson()))
                .programmingLanguages(parser.fromJsonList(analysis.getProgrammingLanguagesJson()))
                .frameworks(parser.fromJsonList(analysis.getFrameworksJson()))
                .projectsSummary(analysis.getProjectsSummary())
                .educationSummary(analysis.getEducationSummary())
                .experienceSummary(analysis.getExperienceSummary())
                .strengths(parser.fromJsonList(analysis.getStrengthsJson()))
                .weaknesses(parser.fromJsonList(analysis.getWeaknessesJson()))
                .missingKeywords(parser.fromJsonList(analysis.getMissingKeywordsJson()))
                .improvementSuggestions(parser.fromJsonList(analysis.getImprovementSuggestionsJson()))
                .analyzedAt(analysis.getAnalyzedAt())
                .build();
    }
}
