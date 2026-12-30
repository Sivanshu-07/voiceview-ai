package com.voiceviewai.service;

import com.voiceviewai.dto.response.InterviewAnswerResponse;
import com.voiceviewai.dto.response.InterviewEvaluationResponse;
import org.springframework.web.multipart.MultipartFile;

public interface InterviewAnswerService {

    InterviewAnswerResponse submitAudioAnswer(Long interviewId,
                                              Long questionId,
                                              MultipartFile audioFile,
                                              Double durationSeconds);

    InterviewEvaluationResponse completeAndEvaluateInterview(Long interviewId);

    InterviewEvaluationResponse getInterviewReport(Long interviewId);
}
