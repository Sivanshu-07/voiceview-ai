package com.voiceviewai.service.impl;

import com.voiceviewai.config.StorageProperties;
import com.voiceviewai.dto.response.InterviewAnswerResponse;
import com.voiceviewai.dto.response.InterviewEvaluationResponse;
import com.voiceviewai.dto.response.InterviewQuestionResponse;
import com.voiceviewai.entity.Interview;
import com.voiceviewai.entity.InterviewAnswer;
import com.voiceviewai.entity.InterviewEvaluation;
import com.voiceviewai.entity.InterviewQuestion;
import com.voiceviewai.entity.enums.InterviewStatus;
import com.voiceviewai.exception.BadRequestException;
import com.voiceviewai.exception.ResourceNotFoundException;
import com.voiceviewai.integration.gemini.GeminiAnswerEvaluationResult;
import com.voiceviewai.integration.gemini.GeminiClient;
import com.voiceviewai.integration.gemini.GeminiInterviewReportResult;
import com.voiceviewai.integration.gemini.GeminiJsonParser;
import com.voiceviewai.integration.gemini.GeminiPromptFactory;
import com.voiceviewai.integration.whisper.WhisperClient;
import com.voiceviewai.repository.InterviewAnswerRepository;
import com.voiceviewai.repository.InterviewEvaluationRepository;
import com.voiceviewai.repository.InterviewQuestionRepository;
import com.voiceviewai.repository.InterviewRepository;
import com.voiceviewai.security.SecurityUtils;
import com.voiceviewai.service.InterviewAnswerService;
import com.voiceviewai.util.FileValidationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewAnswerServiceImpl implements InterviewAnswerService {

    private final InterviewRepository interviewRepository;
    private final InterviewQuestionRepository questionRepository;
    private final InterviewAnswerRepository answerRepository;
    private final InterviewEvaluationRepository evaluationRepository;
    private final StorageProperties storageProperties;
    private final WhisperClient whisperClient;
    private final GeminiClient geminiClient;
    private final GeminiJsonParser geminiJsonParser;

    @Override
    @Transactional
    public InterviewAnswerResponse submitAudioAnswer(Long interviewId,
                                                     Long questionId,
                                                     MultipartFile audioFile,
                                                     Double durationSeconds) {
        Long userId = SecurityUtils.getCurrentUserId();
        Interview interview = interviewRepository.findByIdAndUserId(interviewId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found."));

        InterviewQuestion question = questionRepository.findByIdAndInterviewUserId(questionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview question not found."));

        if (!question.getInterview().getId().equals(interview.getId())) {
            throw new ResourceNotFoundException("Question does not belong to this interview.");
        }

        FileValidationUtil.validateAudioUpload(audioFile, storageProperties.getMaxAudioSizeBytes());
        byte[] audioBytes = readAudioBytes(audioFile);
        String safeFilename = FileValidationUtil.sanitizeFilename(audioFile.getOriginalFilename(), "answer.webm");

        String transcribedText;
        if (whisperClient.isConfigured()) {
            transcribedText = whisperClient.transcribe(audioBytes, safeFilename);
        } else {
            log.info("OPENAI_API_KEY is not configured; using Gemini audio transcription fallback.");
            transcribedText = geminiClient.transcribeAudio(audioBytes, safeFilename);
        }

        String evaluationPrompt = GeminiPromptFactory.buildAnswerEvaluationPrompt(
                interview.getJobRole(),
                interview.getExperienceLevel(),
                question.getQuestionText(),
                question.getTopic(),
                transcribedText
        );
        String aiJson = geminiClient.generateJson(
                GeminiPromptFactory.answerEvaluationSystemInstruction(),
                evaluationPrompt
        );
        GeminiAnswerEvaluationResult evaluation = geminiJsonParser.parseAnswerEvaluation(aiJson);

        InterviewAnswer answer = answerRepository.findByQuestionId(question.getId())
                .orElseGet(() -> InterviewAnswer.builder().question(question).build());

        answer.setAudioOriginalFilename(safeFilename);
        answer.setAudioDurationSeconds(durationSeconds);
        answer.setTranscribedText(transcribedText);
        answer.setTechnicalAccuracyScore(evaluation.getTechnicalAccuracyScore());
        answer.setRelevanceScore(evaluation.getRelevanceScore());
        answer.setCompletenessScore(evaluation.getCompletenessScore());
        answer.setClarityScore(evaluation.getClarityScore());
        answer.setTopicUnderstandingScore(evaluation.getTopicUnderstandingScore());
        answer.setQuestionScore(evaluation.getQuestionScore());
        answer.setFeedback(evaluation.getFeedback());
        answer.setEvaluatedAt(Instant.now());

        InterviewAnswer saved = answerRepository.save(answer);
        return InterviewAnswerResponse.fromEntity(saved);
    }

    @Override
    @Transactional
    public InterviewEvaluationResponse completeAndEvaluateInterview(Long interviewId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Interview interview = interviewRepository.findByIdAndUserId(interviewId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found."));

        List<InterviewQuestion> questions =
                questionRepository.findByInterviewIdOrderByQuestionOrderAsc(interview.getId());

        StringBuilder transcriptBuilder = new StringBuilder();
        int answeredCount = 0;

        for (InterviewQuestion question : questions) {
            InterviewAnswer answer = question.getAnswer();
            transcriptBuilder.append("Question ").append(question.getQuestionOrder())
                    .append(" (Topic: ").append(question.getTopic()).append("): ")
                    .append(question.getQuestionText()).append("\n");

            if (answer != null && answer.getTranscribedText() != null && !answer.getTranscribedText().isBlank()) {
                answeredCount++;
                transcriptBuilder.append("Answer: ").append(answer.getTranscribedText()).append("\n");
                transcriptBuilder.append("Question Score: ").append(answer.getQuestionScore()).append("/100\n\n");
            } else {
                transcriptBuilder.append("Answer: [Not answered]\n\n");
            }
        }

        if (answeredCount == 0) {
            throw new BadRequestException(
                    "Please record and submit at least one answer before finishing the interview."
            );
        }

        String reportPrompt = GeminiPromptFactory.buildInterviewReportPrompt(
                interview.getJobRole(),
                interview.getExperienceLevel(),
                transcriptBuilder.toString()
        );
        String aiJson = geminiClient.generateJson(
                GeminiPromptFactory.interviewReportSystemInstruction(),
                reportPrompt
        );
        GeminiInterviewReportResult report = geminiJsonParser.parseInterviewReport(aiJson);

        InterviewEvaluation evaluation = evaluationRepository.findByInterviewId(interview.getId())
                .orElseGet(() -> InterviewEvaluation.builder().interview(interview).build());

        evaluation.setOverallScore(report.getOverallScore());
        evaluation.setTechnicalKnowledgeAssessment(report.getTechnicalKnowledgeAssessment());
        evaluation.setAnswerQualitySummary(report.getAnswerQualitySummary());
        evaluation.setStrengthsJson(geminiJsonParser.toJson(report.getStrengths()));
        evaluation.setWeaknessesJson(geminiJsonParser.toJson(report.getWeaknesses()));
        evaluation.setAreasForImprovementJson(geminiJsonParser.toJson(report.getAreasForImprovement()));
        evaluation.setRecommendedTopicsJson(geminiJsonParser.toJson(report.getRecommendedTopics()));
        evaluation.setPersonalizedSuggestionsJson(geminiJsonParser.toJson(report.getPersonalizedSuggestions()));
        evaluation.setOverallSummary(report.getOverallSummary());

        InterviewEvaluation savedEvaluation = evaluationRepository.save(evaluation);

        interview.setStatus(InterviewStatus.COMPLETED);
        interview.setOverallScore(report.getOverallScore());
        interview.setCompletedAt(Instant.now());
        Interview savedInterview = interviewRepository.save(interview);

        List<InterviewQuestionResponse> questionDtos = questions.stream()
                .map(InterviewQuestionResponse::fromEntity)
                .toList();

        return InterviewEvaluationResponse.fromEntities(
                savedInterview,
                savedEvaluation,
                questionDtos,
                geminiJsonParser
        );
    }

    @Override
    @Transactional(readOnly = true)
    public InterviewEvaluationResponse getInterviewReport(Long interviewId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Interview interview = interviewRepository.findByIdAndUserId(interviewId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found."));

        InterviewEvaluation evaluation = evaluationRepository
                .findByInterviewIdAndInterviewUserId(interview.getId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Evaluation report is not available yet. Finish the interview first."
                ));

        List<InterviewQuestionResponse> questions =
                questionRepository.findByInterviewIdOrderByQuestionOrderAsc(interview.getId()).stream()
                        .map(InterviewQuestionResponse::fromEntity)
                        .toList();

        return InterviewEvaluationResponse.fromEntities(
                interview,
                evaluation,
                questions,
                geminiJsonParser
        );
    }

    private byte[] readAudioBytes(MultipartFile audioFile) {
        try {
            return audioFile.getBytes();
        } catch (IOException ex) {
            throw new BadRequestException("Could not read uploaded audio bytes.");
        }
    }
}
