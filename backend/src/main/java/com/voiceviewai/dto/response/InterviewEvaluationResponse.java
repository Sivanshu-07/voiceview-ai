package com.voiceviewai.dto.response;

import com.voiceviewai.entity.Interview;
import com.voiceviewai.entity.InterviewEvaluation;
import com.voiceviewai.integration.gemini.GeminiJsonParser;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
public class InterviewEvaluationResponse {

    private final Long id;
    private final Long interviewId;
    private final String jobRoleLabel;
    private final String experienceLevelLabel;
    private final Integer overallScore;
    private final String technicalKnowledgeAssessment;
    private final String answerQualitySummary;
    private final List<String> strengths;
    private final List<String> weaknesses;
    private final List<String> areasForImprovement;
    private final List<String> recommendedTopics;
    private final List<String> personalizedSuggestions;
    private final String overallSummary;
    private final Instant evaluatedAt;
    private final List<InterviewQuestionResponse> questions;

    public static InterviewEvaluationResponse fromEntities(Interview interview,
                                                           InterviewEvaluation evaluation,
                                                           List<InterviewQuestionResponse> questions,
                                                           GeminiJsonParser parser) {
        return InterviewEvaluationResponse.builder()
                .id(evaluation.getId())
                .interviewId(interview.getId())
                .jobRoleLabel(interview.getJobRole().getDisplayName())
                .experienceLevelLabel(interview.getExperienceLevel().getDisplayName())
                .overallScore(evaluation.getOverallScore())
                .technicalKnowledgeAssessment(evaluation.getTechnicalKnowledgeAssessment())
                .answerQualitySummary(evaluation.getAnswerQualitySummary())
                .strengths(parser.fromJsonList(evaluation.getStrengthsJson()))
                .weaknesses(parser.fromJsonList(evaluation.getWeaknessesJson()))
                .areasForImprovement(parser.fromJsonList(evaluation.getAreasForImprovementJson()))
                .recommendedTopics(parser.fromJsonList(evaluation.getRecommendedTopicsJson()))
                .personalizedSuggestions(parser.fromJsonList(evaluation.getPersonalizedSuggestionsJson()))
                .overallSummary(evaluation.getOverallSummary())
                .evaluatedAt(evaluation.getEvaluatedAt())
                .questions(questions)
                .build();
    }
}
