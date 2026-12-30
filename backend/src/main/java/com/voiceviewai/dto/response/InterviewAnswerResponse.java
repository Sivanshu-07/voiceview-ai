package com.voiceviewai.dto.response;

import com.voiceviewai.entity.InterviewAnswer;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class InterviewAnswerResponse {

    private final Long id;
    private final Long questionId;
    private final String transcribedText;
    private final Double audioDurationSeconds;
    private final Integer technicalAccuracyScore;
    private final Integer relevanceScore;
    private final Integer completenessScore;
    private final Integer clarityScore;
    private final Integer topicUnderstandingScore;
    private final Integer questionScore;
    private final String feedback;
    private final Instant submittedAt;
    private final Instant evaluatedAt;

    public static InterviewAnswerResponse fromEntity(InterviewAnswer answer) {
        return InterviewAnswerResponse.builder()
                .id(answer.getId())
                .questionId(answer.getQuestion().getId())
                .transcribedText(answer.getTranscribedText())
                .audioDurationSeconds(answer.getAudioDurationSeconds())
                .technicalAccuracyScore(answer.getTechnicalAccuracyScore())
                .relevanceScore(answer.getRelevanceScore())
                .completenessScore(answer.getCompletenessScore())
                .clarityScore(answer.getClarityScore())
                .topicUnderstandingScore(answer.getTopicUnderstandingScore())
                .questionScore(answer.getQuestionScore())
                .feedback(answer.getFeedback())
                .submittedAt(answer.getSubmittedAt())
                .evaluatedAt(answer.getEvaluatedAt())
                .build();
    }
}
