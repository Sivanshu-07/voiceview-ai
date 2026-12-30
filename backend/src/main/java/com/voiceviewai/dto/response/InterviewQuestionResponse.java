package com.voiceviewai.dto.response;

import com.voiceviewai.entity.InterviewAnswer;
import com.voiceviewai.entity.InterviewQuestion;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class InterviewQuestionResponse {

    private final Long id;
    private final Integer questionOrder;
    private final String questionText;
    private final String topic;
    private final String difficulty;
    private final boolean answered;
    private final String transcribedText;
    private final Integer technicalAccuracyScore;
    private final Integer relevanceScore;
    private final Integer completenessScore;
    private final Integer clarityScore;
    private final Integer topicUnderstandingScore;
    private final Integer questionScore;
    private final String feedback;

    public static InterviewQuestionResponse fromEntity(InterviewQuestion question) {
        InterviewAnswer answer = question.getAnswer();
        return InterviewQuestionResponse.builder()
                .id(question.getId())
                .questionOrder(question.getQuestionOrder())
                .questionText(question.getQuestionText())
                .topic(question.getTopic())
                .difficulty(question.getDifficulty())
                .answered(answer != null)
                .transcribedText(answer != null ? answer.getTranscribedText() : null)
                .technicalAccuracyScore(answer != null ? answer.getTechnicalAccuracyScore() : null)
                .relevanceScore(answer != null ? answer.getRelevanceScore() : null)
                .completenessScore(answer != null ? answer.getCompletenessScore() : null)
                .clarityScore(answer != null ? answer.getClarityScore() : null)
                .topicUnderstandingScore(answer != null ? answer.getTopicUnderstandingScore() : null)
                .questionScore(answer != null ? answer.getQuestionScore() : null)
                .feedback(answer != null ? answer.getFeedback() : null)
                .build();
    }
}
