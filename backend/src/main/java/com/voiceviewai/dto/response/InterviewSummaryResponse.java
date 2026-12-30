package com.voiceviewai.dto.response;

import com.voiceviewai.entity.Interview;
import com.voiceviewai.entity.enums.ExperienceLevel;
import com.voiceviewai.entity.enums.InterviewStatus;
import com.voiceviewai.entity.enums.JobRole;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class InterviewSummaryResponse {

    private final Long id;
    private final JobRole jobRole;
    private final String jobRoleLabel;
    private final ExperienceLevel experienceLevel;
    private final String experienceLevelLabel;
    private final InterviewStatus status;
    private final Integer totalQuestions;
    private final Integer answeredQuestions;
    private final Integer overallScore;
    private final Long resumeId;
    private final Instant createdAt;
    private final Instant completedAt;

    public static InterviewSummaryResponse fromEntity(Interview interview, int answeredCount) {
        return InterviewSummaryResponse.builder()
                .id(interview.getId())
                .jobRole(interview.getJobRole())
                .jobRoleLabel(interview.getJobRole().getDisplayName())
                .experienceLevel(interview.getExperienceLevel())
                .experienceLevelLabel(interview.getExperienceLevel().getDisplayName())
                .status(interview.getStatus())
                .totalQuestions(interview.getTotalQuestions())
                .answeredQuestions(answeredCount)
                .overallScore(interview.getOverallScore())
                .resumeId(interview.getResume() != null ? interview.getResume().getId() : null)
                .createdAt(interview.getCreatedAt())
                .completedAt(interview.getCompletedAt())
                .build();
    }
}
