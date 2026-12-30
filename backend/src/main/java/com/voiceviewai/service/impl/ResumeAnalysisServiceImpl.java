package com.voiceviewai.service.impl;

import com.voiceviewai.dto.response.ResumeAnalysisResponse;
import com.voiceviewai.entity.Resume;
import com.voiceviewai.entity.ResumeAnalysis;
import com.voiceviewai.entity.User;
import com.voiceviewai.exception.ResourceNotFoundException;
import com.voiceviewai.integration.gemini.GeminiClient;
import com.voiceviewai.integration.gemini.GeminiJsonParser;
import com.voiceviewai.integration.gemini.GeminiPromptFactory;
import com.voiceviewai.integration.gemini.GeminiResumeAnalysisResult;
import com.voiceviewai.repository.ResumeAnalysisRepository;
import com.voiceviewai.repository.ResumeRepository;
import com.voiceviewai.security.SecurityUtils;
import com.voiceviewai.service.ResumeAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ResumeAnalysisServiceImpl implements ResumeAnalysisService {

    private final ResumeRepository resumeRepository;
    private final ResumeAnalysisRepository resumeAnalysisRepository;
    private final GeminiClient geminiClient;
    private final GeminiJsonParser geminiJsonParser;

    @Override
    @Transactional
    public ResumeAnalysisResponse analyzeResume(Long resumeId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Resume resume = resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found."));

        User owner = resume.getUser();
        String prompt = GeminiPromptFactory.buildResumeAnalysisPrompt(
                resume.getExtractedText(),
                owner.getTargetRole(),
                owner.getExperienceLevel()
        );

        String aiJson = geminiClient.generateJson(
                GeminiPromptFactory.resumeAnalysisSystemInstruction(),
                prompt
        );
        GeminiResumeAnalysisResult parsed = geminiJsonParser.parseResumeAnalysis(aiJson);

        ResumeAnalysis analysis = resumeAnalysisRepository.findByResumeId(resume.getId())
                .orElseGet(() -> ResumeAnalysis.builder().resume(resume).build());

        analysis.setOverallScore(parsed.getOverallScore());
        analysis.setTechnicalSkillsJson(geminiJsonParser.toJson(parsed.getTechnicalSkills()));
        analysis.setProgrammingLanguagesJson(geminiJsonParser.toJson(parsed.getProgrammingLanguages()));
        analysis.setFrameworksJson(geminiJsonParser.toJson(parsed.getFrameworks()));
        analysis.setProjectsSummary(parsed.getProjectsSummary());
        analysis.setEducationSummary(parsed.getEducationSummary());
        analysis.setExperienceSummary(parsed.getExperienceSummary());
        analysis.setStrengthsJson(geminiJsonParser.toJson(parsed.getStrengths()));
        analysis.setWeaknessesJson(geminiJsonParser.toJson(parsed.getWeaknesses()));
        analysis.setMissingKeywordsJson(geminiJsonParser.toJson(parsed.getMissingKeywords()));
        analysis.setImprovementSuggestionsJson(geminiJsonParser.toJson(parsed.getImprovementSuggestions()));

        ResumeAnalysis saved = resumeAnalysisRepository.save(analysis);
        return ResumeAnalysisResponse.fromEntity(saved, geminiJsonParser);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeAnalysisResponse getResumeAnalysis(Long resumeId) {
        Long userId = SecurityUtils.getCurrentUserId();
        ResumeAnalysis analysis = resumeAnalysisRepository
                .findByResumeIdAndResumeUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Analysis not found for this resume. Run analysis first."
                ));
        return ResumeAnalysisResponse.fromEntity(analysis, geminiJsonParser);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeAnalysisResponse getLatestAnalysis() {
        Long userId = SecurityUtils.getCurrentUserId();
        ResumeAnalysis analysis = resumeAnalysisRepository
                .findFirstByResumeUserIdOrderByAnalyzedAtDesc(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No resume analysis found yet."));
        return ResumeAnalysisResponse.fromEntity(analysis, geminiJsonParser);
    }
}
