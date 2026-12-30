package com.voiceviewai.dto.response;

import com.voiceviewai.entity.Resume;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ResumeDetailResponse {

    private final Long id;
    private final String originalFilename;
    private final String contentType;
    private final Long fileSizeBytes;
    private final String extractedText;
    private final int characterCount;
    private final boolean analyzed;
    private final Instant createdAt;
    private final Instant updatedAt;

    public static ResumeDetailResponse fromEntity(Resume resume) {
        String text = resume.getExtractedText() != null ? resume.getExtractedText() : "";
        return ResumeDetailResponse.builder()
                .id(resume.getId())
                .originalFilename(resume.getOriginalFilename())
                .contentType(resume.getContentType())
                .fileSizeBytes(resume.getFileSizeBytes())
                .extractedText(text)
                .characterCount(text.length())
                .analyzed(resume.getAnalysis() != null)
                .createdAt(resume.getCreatedAt())
                .updatedAt(resume.getUpdatedAt())
                .build();
    }
}
