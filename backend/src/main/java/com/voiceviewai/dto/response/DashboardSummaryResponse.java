package com.voiceviewai.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class DashboardSummaryResponse {

    private final long totalCompletedInterviews;
    private final Double averageInterviewScore;
    private final Integer latestInterviewScore;
    private final Integer latestResumeScore;
    private final Long latestResumeId;
    private final List<InterviewSummaryResponse> recentInterviews;
    private final List<String> skillImprovementSuggestions;
}
