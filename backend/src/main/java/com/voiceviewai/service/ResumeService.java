package com.voiceviewai.service;

import com.voiceviewai.dto.response.ResumeDetailResponse;
import com.voiceviewai.dto.response.ResumeResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ResumeService {

    ResumeResponse uploadResume(MultipartFile file);

    List<ResumeResponse> getMyResumes();

    ResumeDetailResponse getResumeById(Long resumeId);

    void deleteResume(Long resumeId);
}
