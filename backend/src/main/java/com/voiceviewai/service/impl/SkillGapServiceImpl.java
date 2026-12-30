package com.voiceviewai.service.impl;

import com.voiceviewai.dto.request.SkillGapRequest;
import com.voiceviewai.dto.response.SkillGapReportResponse;
import com.voiceviewai.entity.Resume;
import com.voiceviewai.entity.SkillGapReport;
import com.voiceviewai.entity.User;
import com.voiceviewai.exception.ResourceNotFoundException;
import com.voiceviewai.integration.gemini.GeminiClient;
import com.voiceviewai.integration.gemini.GeminiJsonParser;
import com.voiceviewai.integration.gemini.GeminiPromptFactory;
import com.voiceviewai.integration.gemini.GeminiSkillGapResult;
import com.voiceviewai.repository.ResumeRepository;
import com.voiceviewai.repository.SkillGapReportRepository;
import com.voiceviewai.repository.UserRepository;
import com.voiceviewai.security.SecurityUtils;
import com.voiceviewai.service.SkillGapService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillGapServiceImpl implements SkillGapService {

    private final SkillGapReportRepository skillGapReportRepository;
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final GeminiClient geminiClient;
    private final GeminiJsonParser geminiJsonParser;

    @Override
    @Transactional
    public SkillGapReportResponse generateReport(SkillGapRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
        Resume resume = resumeRepository.findByIdAndUserId(request.getResumeId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found."));

        String prompt = GeminiPromptFactory.buildSkillGapPrompt(
                resume.getExtractedText(),
                request.getTargetJobRole(),
                request.getExperienceLevel()
        );
        String aiJson = geminiClient.generateJson(
                GeminiPromptFactory.skillGapSystemInstruction(),
                prompt
        );
        GeminiSkillGapResult result = geminiJsonParser.parseSkillGapReport(aiJson);

        SkillGapReport report = SkillGapReport.builder()
                .user(user)
                .resume(resume)
                .targetJobRole(request.getTargetJobRole())
                .experienceLevel(request.getExperienceLevel())
                .matchPercentage(result.getMatchPercentage())
                .existingSkillsJson(geminiJsonParser.toJson(result.getExistingSkills()))
                .missingSkillsJson(geminiJsonParser.toJson(result.getMissingSkills()))
                .skillsToImproveJson(geminiJsonParser.toJson(result.getSkillsToImprove()))
                .recommendedTechnologiesJson(geminiJsonParser.toJson(result.getRecommendedTechnologies()))
                .learningRoadmapJson(geminiJsonParser.toJson(result.getLearningRoadmap()))
                .build();

        SkillGapReport saved = skillGapReportRepository.save(report);
        return SkillGapReportResponse.fromEntity(saved, geminiJsonParser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillGapReportResponse> getMyReports() {
        Long userId = SecurityUtils.getCurrentUserId();
        return skillGapReportRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(report -> SkillGapReportResponse.fromEntity(report, geminiJsonParser))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SkillGapReportResponse getReportById(Long reportId) {
        Long userId = SecurityUtils.getCurrentUserId();
        SkillGapReport report = skillGapReportRepository.findByIdAndUserId(reportId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill gap report not found."));
        return SkillGapReportResponse.fromEntity(report, geminiJsonParser);
    }
}
