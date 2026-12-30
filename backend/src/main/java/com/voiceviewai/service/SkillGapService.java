package com.voiceviewai.service;

import com.voiceviewai.dto.request.SkillGapRequest;
import com.voiceviewai.dto.response.SkillGapReportResponse;

import java.util.List;

public interface SkillGapService {

    SkillGapReportResponse generateReport(SkillGapRequest request);

    List<SkillGapReportResponse> getMyReports();

    SkillGapReportResponse getReportById(Long reportId);
}
