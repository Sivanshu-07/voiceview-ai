package com.voiceviewai.controller;

import com.voiceviewai.dto.request.SkillGapRequest;
import com.voiceviewai.dto.response.SkillGapReportResponse;
import com.voiceviewai.service.SkillGapService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/skill-gaps")
@RequiredArgsConstructor
public class SkillGapController {

    private final SkillGapService skillGapService;

    @PostMapping
    public ResponseEntity<SkillGapReportResponse> generateReport(
            @Valid @RequestBody SkillGapRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(skillGapService.generateReport(request));
    }

    @GetMapping
    public ResponseEntity<List<SkillGapReportResponse>> getMyReports() {
        return ResponseEntity.ok(skillGapService.getMyReports());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SkillGapReportResponse> getReportById(@PathVariable Long id) {
        return ResponseEntity.ok(skillGapService.getReportById(id));
    }
}
