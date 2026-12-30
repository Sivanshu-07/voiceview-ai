package com.voiceviewai.service.impl;

import com.voiceviewai.dto.response.DashboardSummaryResponse;
import com.voiceviewai.dto.response.InterviewSummaryResponse;
import com.voiceviewai.entity.Interview;
import com.voiceviewai.entity.ResumeAnalysis;
import com.voiceviewai.entity.SkillGapReport;
import com.voiceviewai.entity.enums.InterviewStatus;
import com.voiceviewai.integration.gemini.GeminiJsonParser;
import com.voiceviewai.repository.InterviewAnswerRepository;
import com.voiceviewai.repository.InterviewRepository;
import com.voiceviewai.repository.ResumeAnalysisRepository;
import com.voiceviewai.repository.SkillGapReportRepository;
import com.voiceviewai.security.SecurityUtils;
import com.voiceviewai.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private static final int RECENT_LIMIT = 5;
    private static final int MAX_SUGGESTIONS = 6;

    private final InterviewRepository interviewRepository;
    private final InterviewAnswerRepository answerRepository;
    private final ResumeAnalysisRepository resumeAnalysisRepository;
    private final SkillGapReportRepository skillGapReportRepository;
    private final GeminiJsonParser geminiJsonParser;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary() {
        Long userId = SecurityUtils.getCurrentUserId();

        long completedCount = interviewRepository.countByUserIdAndStatus(userId, InterviewStatus.COMPLETED);
        Double averageScoreRaw = interviewRepository.findAverageScoreByUserIdAndStatus(userId, InterviewStatus.COMPLETED);
        Double averageScore = averageScoreRaw != null ? Math.round(averageScoreRaw * 10.0) / 10.0 : null;

        Optional<Interview> latestCompleted =
                interviewRepository.findFirstByUserIdAndStatusOrderByCompletedAtDesc(userId, InterviewStatus.COMPLETED);
        Integer latestInterviewScore = latestCompleted.map(Interview::getOverallScore).orElse(null);

        Optional<ResumeAnalysis> latestAnalysis =
                resumeAnalysisRepository.findFirstByResumeUserIdOrderByAnalyzedAtDesc(userId);
        Integer latestResumeScore = latestAnalysis.map(ResumeAnalysis::getOverallScore).orElse(null);
        Long latestResumeId = latestAnalysis.map(a -> a.getResume().getId()).orElse(null);

        List<InterviewSummaryResponse> recentInterviews = interviewRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .limit(RECENT_LIMIT)
                .map(interview -> InterviewSummaryResponse.fromEntity(
                        interview,
                        (int) answerRepository.countByQuestionInterviewId(interview.getId())
                ))
                .toList();

        Set<String> suggestionSet = new LinkedHashSet<>();
        Optional<SkillGapReport> latestSkillGap =
                skillGapReportRepository.findFirstByUserIdOrderByCreatedAtDesc(userId);
        latestSkillGap.ifPresent(report -> {
            suggestionSet.addAll(geminiJsonParser.fromJsonList(report.getMissingSkillsJson()));
            suggestionSet.addAll(geminiJsonParser.fromJsonList(report.getRecommendedTechnologiesJson()));
        });
        latestAnalysis.ifPresent(analysis ->
                suggestionSet.addAll(geminiJsonParser.fromJsonList(analysis.getImprovementSuggestionsJson()))
        );

        List<String> suggestions = new ArrayList<>(suggestionSet);
        if (suggestions.size() > MAX_SUGGESTIONS) {
            suggestions = suggestions.subList(0, MAX_SUGGESTIONS);
        }

        return DashboardSummaryResponse.builder()
                .totalCompletedInterviews(completedCount)
                .averageInterviewScore(averageScore)
                .latestInterviewScore(latestInterviewScore)
                .latestResumeScore(latestResumeScore)
                .latestResumeId(latestResumeId)
                .recentInterviews(recentInterviews)
                .skillImprovementSuggestions(suggestions)
                .build();
    }
}
