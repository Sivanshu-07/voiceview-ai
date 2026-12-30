package com.voiceviewai.controller;

import com.voiceviewai.dto.request.StartInterviewRequest;
import com.voiceviewai.dto.response.InterviewAnswerResponse;
import com.voiceviewai.dto.response.InterviewDetailResponse;
import com.voiceviewai.dto.response.InterviewEvaluationResponse;
import com.voiceviewai.dto.response.InterviewOptionsResponse;
import com.voiceviewai.dto.response.InterviewSummaryResponse;
import com.voiceviewai.service.InterviewAnswerService;
import com.voiceviewai.service.InterviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;
    private final InterviewAnswerService interviewAnswerService;

    @GetMapping("/options")
    public ResponseEntity<InterviewOptionsResponse> getOptions() {
        return ResponseEntity.ok(interviewService.getInterviewOptions());
    }

    @PostMapping
    public ResponseEntity<InterviewDetailResponse> startInterview(
            @Valid @RequestBody StartInterviewRequest request) {
        InterviewDetailResponse response = interviewService.startInterview(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<InterviewSummaryResponse>> getMyInterviews() {
        return ResponseEntity.ok(interviewService.getMyInterviews());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InterviewDetailResponse> getInterviewById(@PathVariable Long id) {
        return ResponseEntity.ok(interviewService.getInterviewById(id));
    }

    @PostMapping(
            value = "/{interviewId}/questions/{questionId}/answer",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<InterviewAnswerResponse> submitAudioAnswer(
            @PathVariable Long interviewId,
            @PathVariable Long questionId,
            @RequestParam("audio") MultipartFile audioFile,
            @RequestParam(value = "durationSeconds", required = false) Double durationSeconds) {
        return ResponseEntity.ok(
                interviewAnswerService.submitAudioAnswer(interviewId, questionId, audioFile, durationSeconds)
        );
    }

    @PostMapping("/{interviewId}/complete")
    public ResponseEntity<InterviewEvaluationResponse> completeInterview(@PathVariable Long interviewId) {
        return ResponseEntity.ok(interviewAnswerService.completeAndEvaluateInterview(interviewId));
    }

    @GetMapping("/{interviewId}/report")
    public ResponseEntity<InterviewEvaluationResponse> getInterviewReport(@PathVariable Long interviewId) {
        return ResponseEntity.ok(interviewAnswerService.getInterviewReport(interviewId));
    }
}
