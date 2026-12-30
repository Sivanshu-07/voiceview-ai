package com.voiceviewai.integration.gemini;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class GeminiSkillGapResult {

    private final int matchPercentage;
    private final List<String> existingSkills;
    private final List<String> missingSkills;
    private final List<String> skillsToImprove;
    private final List<String> recommendedTechnologies;
    private final List<String> learningRoadmap;
}
