package com.voiceviewai.controller;

import com.voiceviewai.dto.response.ResumeAnalysisResponse;
import com.voiceviewai.service.ResumeAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeAnalysisController {

    private final ResumeAnalysisService resumeAnalysisService;

    @PostMapping("/{resumeId}/analyze")
    public ResponseEntity<ResumeAnalysisResponse> analyzeResume(@PathVariable Long resumeId) {
        return ResponseEntity.ok(resumeAnalysisService.analyzeResume(resumeId));
    }

    @GetMapping("/{resumeId}/analysis")
    public ResponseEntity<ResumeAnalysisResponse> getResumeAnalysis(@PathVariable Long resumeId) {
        return ResponseEntity.ok(resumeAnalysisService.getResumeAnalysis(resumeId));
    }

    @GetMapping("/analysis/latest")
    public ResponseEntity<ResumeAnalysisResponse> getLatestAnalysis() {
        return ResponseEntity.ok(resumeAnalysisService.getLatestAnalysis());
    }
}
