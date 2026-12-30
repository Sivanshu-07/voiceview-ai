package com.voiceviewai.service.impl;

import com.voiceviewai.dto.request.StartInterviewRequest;
import com.voiceviewai.dto.response.InterviewDetailResponse;
import com.voiceviewai.dto.response.InterviewOptionsResponse;
import com.voiceviewai.dto.response.InterviewQuestionResponse;
import com.voiceviewai.dto.response.InterviewSummaryResponse;
import com.voiceviewai.entity.Interview;
import com.voiceviewai.entity.InterviewQuestion;
import com.voiceviewai.entity.Resume;
import com.voiceviewai.entity.User;
import com.voiceviewai.entity.enums.ExperienceLevel;
import com.voiceviewai.entity.enums.InterviewStatus;
import com.voiceviewai.entity.enums.JobRole;
import com.voiceviewai.exception.ResourceNotFoundException;
import com.voiceviewai.integration.gemini.GeminiClient;
import com.voiceviewai.integration.gemini.GeminiInterviewQuestion;
import com.voiceviewai.integration.gemini.GeminiJsonParser;
import com.voiceviewai.integration.gemini.GeminiPromptFactory;
import com.voiceviewai.repository.InterviewAnswerRepository;
import com.voiceviewai.repository.InterviewQuestionRepository;
import com.voiceviewai.repository.InterviewRepository;
import com.voiceviewai.repository.ResumeRepository;
import com.voiceviewai.repository.UserRepository;
import com.voiceviewai.security.SecurityUtils;
import com.voiceviewai.service.InterviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InterviewServiceImpl implements InterviewService {

    private static final int DEFAULT_QUESTION_COUNT = 5;

    private final InterviewRepository interviewRepository;
    private final InterviewQuestionRepository questionRepository;
    private final InterviewAnswerRepository answerRepository;
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final GeminiClient geminiClient;
    private final GeminiJsonParser geminiJsonParser;

    @Override
    public InterviewOptionsResponse getInterviewOptions() {
        List<InterviewOptionsResponse.OptionItem> jobRoles = Arrays.stream(JobRole.values())
                .map(role -> InterviewOptionsResponse.OptionItem.builder()
                        .value(role.name())
                        .label(role.getDisplayName())
                        .build())
                .toList();

        List<InterviewOptionsResponse.OptionItem> experienceLevels =
                Arrays.stream(ExperienceLevel.values())
                        .map(level -> InterviewOptionsResponse.OptionItem.builder()
                                .value(level.name())
                                .label(level.getDisplayName())
                                .build())
                        .toList();

        return InterviewOptionsResponse.builder()
                .jobRoles(jobRoles)
                .experienceLevels(experienceLevels)
                .build();
    }

    @Override
    @Transactional
    public InterviewDetailResponse startInterview(StartInterviewRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));

        Resume linkedResume = null;
        if (request.getResumeId() != null) {
            linkedResume = resumeRepository.findByIdAndUserId(request.getResumeId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Selected resume not found."));
        }

        String prompt = GeminiPromptFactory.buildInterviewQuestionsPrompt(
                request.getJobRole(),
                request.getExperienceLevel(),
                linkedResume != null ? linkedResume.getExtractedText() : null,
                DEFAULT_QUESTION_COUNT
        );

        String aiJson = geminiClient.generateJson(
                GeminiPromptFactory.interviewQuestionsSystemInstruction(),
                prompt
        );
        List<GeminiInterviewQuestion> generated =
                geminiJsonParser.parseInterviewQuestions(aiJson, DEFAULT_QUESTION_COUNT);

        Interview interview = Interview.builder()
                .user(user)
                .resume(linkedResume)
                .jobRole(request.getJobRole())
                .experienceLevel(request.getExperienceLevel())
                .status(InterviewStatus.IN_PROGRESS)
                .totalQuestions(generated.size())
                .build();
        Interview savedInterview = interviewRepository.save(interview);

        List<InterviewQuestion> entities = new ArrayList<>();
        for (int i = 0; i < generated.size(); i++) {
            GeminiInterviewQuestion item = generated.get(i);
            entities.add(InterviewQuestion.builder()
                    .interview(savedInterview)
                    .questionOrder(i + 1)
                    .questionText(item.getQuestionText())
                    .topic(item.getTopic())
                    .difficulty(item.getDifficulty())
                    .build());
        }
        List<InterviewQuestion> savedQuestions = questionRepository.saveAll(entities);
        List<InterviewQuestionResponse> questionDtos = savedQuestions.stream()
                .map(InterviewQuestionResponse::fromEntity)
                .toList();

        return InterviewDetailResponse.fromEntity(savedInterview, questionDtos);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewSummaryResponse> getMyInterviews() {
        Long userId = SecurityUtils.getCurrentUserId();
        return interviewRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(interview -> {
                    int answeredCount = (int) answerRepository.countByQuestionInterviewId(interview.getId());
                    return InterviewSummaryResponse.fromEntity(interview, answeredCount);
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InterviewDetailResponse getInterviewById(Long interviewId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Interview interview = interviewRepository.findByIdAndUserId(interviewId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found."));

        List<InterviewQuestionResponse> questions =
                questionRepository.findByInterviewIdOrderByQuestionOrderAsc(interview.getId()).stream()
                        .map(InterviewQuestionResponse::fromEntity)
                        .toList();

        return InterviewDetailResponse.fromEntity(interview, questions);
    }
}
