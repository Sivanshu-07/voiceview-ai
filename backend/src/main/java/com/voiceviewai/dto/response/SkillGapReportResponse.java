package com.voiceviewai.dto.response;

import com.voiceviewai.entity.SkillGapReport;
import com.voiceviewai.entity.enums.ExperienceLevel;
import com.voiceviewai.entity.enums.JobRole;
import com.voiceviewai.integration.gemini.GeminiJsonParser;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
public class SkillGapReportResponse {

    private final Long id;
    private final Long resumeId;
    private final String resumeFilename;
    private final JobRole targetJobRole;
    private final String targetJobRoleLabel;
    private final ExperienceLevel experienceLevel;
    private final String experienceLevelLabel;
    private final Integer matchPercentage;
    private final List<String> existingSkills;
    private final List<String> missingSkills;
    private final List<String> skillsToImprove;
    private final List<String> recommendedTechnologies;
    private final List<String> learningRoadmap;
    private final Instant createdAt;

    public static SkillGapReportResponse fromEntity(SkillGapReport report, GeminiJsonParser parser) {
        return SkillGapReportResponse.builder()
                .id(report.getId())
                .resumeId(report.getResume().getId())
                .resumeFilename(report.getResume().getOriginalFilename())
                .targetJobRole(report.getTargetJobRole())
                .targetJobRoleLabel(report.getTargetJobRole().getDisplayName())
                .experienceLevel(report.getExperienceLevel())
                .experienceLevelLabel(report.getExperienceLevel().getDisplayName())
                .matchPercentage(report.getMatchPercentage())
                .existingSkills(parser.fromJsonList(report.getExistingSkillsJson()))
                .missingSkills(parser.fromJsonList(report.getMissingSkillsJson()))
                .skillsToImprove(parser.fromJsonList(report.getSkillsToImproveJson()))
                .recommendedTechnologies(parser.fromJsonList(report.getRecommendedTechnologiesJson()))
                .learningRoadmap(parser.fromJsonList(report.getLearningRoadmapJson()))
                .createdAt(report.getCreatedAt())
                .build();
    }
}
