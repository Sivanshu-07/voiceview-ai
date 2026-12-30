package com.voiceviewai.service.impl;

import com.voiceviewai.config.StorageProperties;
import com.voiceviewai.exception.BadRequestException;
import com.voiceviewai.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocalFileStorageServiceImpl implements FileStorageService {

    private final StorageProperties storageProperties;

    @Override
    public String storePdf(byte[] pdfBytes, Long userId) {
        if (userId == null || userId <= 0) {
            throw new BadRequestException("Invalid user identifier for file storage.");
        }

        Path baseDir = resolveBaseDirectory();
        Path userDir = baseDir.resolve("user-" + userId).normalize();
        assertWithinBoundary(baseDir, userDir);

        String generatedFilename = UUID.randomUUID() + ".pdf";
        Path targetPath = userDir.resolve(generatedFilename).normalize();
        assertWithinBoundary(baseDir, targetPath);

        try {
            Files.createDirectories(userDir);
            Files.write(targetPath, pdfBytes, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            return baseDir.relativize(targetPath).toString().replace('\\', '/');
        } catch (IOException ex) {
            log.error("Failed to persist PDF resume for user {}", userId, ex);
            throw new IllegalStateException("Could not store uploaded resume file.");
        }
    }

    @Override
    public void deleteFileQuietly(String relativeStoredPath) {
        if (relativeStoredPath == null || relativeStoredPath.isBlank()) {
            return;
        }
        try {
            Path baseDir = resolveBaseDirectory();
            Path targetPath = baseDir.resolve(relativeStoredPath).normalize();
            assertWithinBoundary(baseDir, targetPath);
            Files.deleteIfExists(targetPath);
        } catch (Exception ex) {
            log.warn("Could not delete stored resume file: {}", ex.getMessage());
        }
    }

    private Path resolveBaseDirectory() {
        return Path.of(storageProperties.getResumeUploadDir()).toAbsolutePath().normalize();
    }

    private void assertWithinBoundary(Path baseDir, Path targetPath) {
        if (!targetPath.startsWith(baseDir) || targetPath.equals(baseDir)) {
            throw new BadRequestException("Invalid file storage path.");
        }
    }
}
