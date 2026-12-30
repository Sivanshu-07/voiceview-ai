package com.voiceviewai.service.impl;

import com.voiceviewai.config.StorageProperties;
import com.voiceviewai.dto.response.ResumeDetailResponse;
import com.voiceviewai.dto.response.ResumeResponse;
import com.voiceviewai.entity.Resume;
import com.voiceviewai.entity.User;
import com.voiceviewai.exception.BadRequestException;
import com.voiceviewai.exception.ResourceNotFoundException;
import com.voiceviewai.repository.ResumeRepository;
import com.voiceviewai.repository.UserRepository;
import com.voiceviewai.security.SecurityUtils;
import com.voiceviewai.service.FileStorageService;
import com.voiceviewai.service.ResumeService;
import com.voiceviewai.util.FileValidationUtil;
import com.voiceviewai.util.PdfTextExtractor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {

    private static final String CANONICAL_PDF_CONTENT_TYPE = "application/pdf";

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final StorageProperties storageProperties;
    private final PdfTextExtractor pdfTextExtractor;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public ResumeResponse uploadResume(MultipartFile file) {
        Long userId = SecurityUtils.getCurrentUserId();
        FileValidationUtil.validatePdfResume(file, storageProperties.getMaxResumeSizeBytes());

        byte[] pdfBytes = readBytes(file);
        String extractedText = pdfTextExtractor.extractText(pdfBytes);
        String safeOriginalName = FileValidationUtil.sanitizeFilename(file.getOriginalFilename());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));

        String storedPath = fileStorageService.storePdf(pdfBytes, userId);
        try {
            Resume resume = Resume.builder()
                    .user(user)
                    .originalFilename(safeOriginalName)
                    .storedFilePath(storedPath)
                    .contentType(CANONICAL_PDF_CONTENT_TYPE)
                    .fileSizeBytes((long) pdfBytes.length)
                    .extractedText(extractedText)
                    .build();

            Resume saved = resumeRepository.save(resume);
            return ResumeResponse.fromEntity(saved);
        } catch (RuntimeException ex) {
            fileStorageService.deleteFileQuietly(storedPath);
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResumeResponse> getMyResumes() {
        Long userId = SecurityUtils.getCurrentUserId();
        return resumeRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(ResumeResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeDetailResponse getResumeById(Long resumeId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Resume resume = resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found."));
        return ResumeDetailResponse.fromEntity(resume);
    }

    @Override
    @Transactional
    public void deleteResume(Long resumeId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Resume resume = resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found."));
        String storedPath = resume.getStoredFilePath();
        resumeRepository.delete(resume);
        fileStorageService.deleteFileQuietly(storedPath);
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException ex) {
            throw new BadRequestException("Could not read uploaded resume bytes.");
        }
    }
}
