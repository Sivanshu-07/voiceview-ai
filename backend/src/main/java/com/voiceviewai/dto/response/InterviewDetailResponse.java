package com.voiceviewai.dto.response;

import com.voiceviewai.entity.Interview;
import com.voiceviewai.entity.enums.ExperienceLevel;
import com.voiceviewai.entity.enums.InterviewStatus;
import com.voiceviewai.entity.enums.JobRole;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
public class InterviewDetailResponse {

    private final Long id;
    private final JobRole jobRole;
    private final String jobRoleLabel;
    private final ExperienceLevel experienceLevel;
    private final String experienceLevelLabel;
    private final InterviewStatus status;
    private final Integer totalQuestions;
    private final Integer overallScore;
    private final Long resumeId;
    private final String resumeFilename;
    private final Instant createdAt;
    private final Instant completedAt;
    private final List<InterviewQuestionResponse> questions;

    public static InterviewDetailResponse fromEntity(Interview interview,
                                                     List<InterviewQuestionResponse> questions) {
        return InterviewDetailResponse.builder()
                .id(interview.getId())
                .jobRole(interview.getJobRole())
                .jobRoleLabel(interview.getJobRole().getDisplayName())
                .experienceLevel(interview.getExperienceLevel())
                .experienceLevelLabel(interview.getExperienceLevel().getDisplayName())
                .status(interview.getStatus())
                .totalQuestions(interview.getTotalQuestions())
                .overallScore(interview.getOverallScore())
                .resumeId(interview.getResume() != null ? interview.getResume().getId() : null)
                .resumeFilename(interview.getResume() != null
                        ? interview.getResume().getOriginalFilename()
                        : null)
                .createdAt(interview.getCreatedAt())
                .completedAt(interview.getCompletedAt())
                .questions(questions)
                .build();
    }
}
