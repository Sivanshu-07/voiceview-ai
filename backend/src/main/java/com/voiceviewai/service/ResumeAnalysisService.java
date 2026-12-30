package com.voiceviewai.service;

import com.voiceviewai.dto.response.ResumeAnalysisResponse;

public interface ResumeAnalysisService {

    ResumeAnalysisResponse analyzeResume(Long resumeId);

    ResumeAnalysisResponse getResumeAnalysis(Long resumeId);

    ResumeAnalysisResponse getLatestAnalysis();
}
