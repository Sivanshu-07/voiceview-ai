package com.voiceviewai.dto.response;

import com.voiceviewai.entity.Resume;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ResumeResponse {

    private static final int PREVIEW_MAX_LENGTH = 260;

    private final Long id;
    private final String originalFilename;
    private final String contentType;
    private final Long fileSizeBytes;
    private final String textPreview;
    private final int characterCount;
    private final boolean analyzed;
    private final Instant createdAt;
    private final Instant updatedAt;

    public static ResumeResponse fromEntity(Resume resume) {
        String text = resume.getExtractedText() != null ? resume.getExtractedText() : "";
        String preview = text.length() > PREVIEW_MAX_LENGTH
                ? text.substring(0, PREVIEW_MAX_LENGTH).trim() + "..."
                : text;

        return ResumeResponse.builder()
                .id(resume.getId())
                .originalFilename(resume.getOriginalFilename())
                .contentType(resume.getContentType())
                .fileSizeBytes(resume.getFileSizeBytes())
                .textPreview(preview)
                .characterCount(text.length())
                .analyzed(resume.getAnalysis() != null)
                .createdAt(resume.getCreatedAt())
                .updatedAt(resume.getUpdatedAt())
                .build();
    }
}
