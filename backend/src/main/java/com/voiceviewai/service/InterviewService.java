package com.voiceviewai.service;

import com.voiceviewai.dto.request.StartInterviewRequest;
import com.voiceviewai.dto.response.InterviewDetailResponse;
import com.voiceviewai.dto.response.InterviewOptionsResponse;
import com.voiceviewai.dto.response.InterviewSummaryResponse;

import java.util.List;

public interface InterviewService {

    InterviewOptionsResponse getInterviewOptions();

    InterviewDetailResponse startInterview(StartInterviewRequest request);

    List<InterviewSummaryResponse> getMyInterviews();

    InterviewDetailResponse getInterviewById(Long interviewId);
}
