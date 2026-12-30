package com.voiceviewai.util;

import com.voiceviewai.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class FileValidationUtilTest {

    private static final long FIVE_MB = 5_242_880L;

    @Test
    void acceptsValidPdfHeaderAndExtension() {
        byte[] content = "%PDF-1.7\nMock PDF payload".getBytes(StandardCharsets.US_ASCII);
        MockMultipartFile file = new MockMultipartFile("file", "cv.pdf", "application/pdf", content);

        assertDoesNotThrow(() -> FileValidationUtil.validatePdfResume(file, FIVE_MB));
    }

    @Test
    void rejectsSpoofedPdfWithoutMagicBytes() {
        byte[] content = "MZ fake executable".getBytes(StandardCharsets.US_ASCII);
        MockMultipartFile file = new MockMultipartFile("file", "cv.pdf", "application/pdf", content);

        assertThrows(BadRequestException.class, () -> FileValidationUtil.validatePdfResume(file, FIVE_MB));
    }

    @Test
    void rejectsOversizedFile() {
        byte[] content = new byte[(int) FIVE_MB + 1];
        System.arraycopy("%PDF-".getBytes(StandardCharsets.US_ASCII), 0, content, 0, 5);
        MockMultipartFile file = new MockMultipartFile("file", "big.pdf", "application/pdf", content);

        assertThrows(BadRequestException.class, () -> FileValidationUtil.validatePdfResume(file, FIVE_MB));
    }

    @Test
    void sanitizesPathTraversalFilename() {
        assertEquals("resume.pdf", FileValidationUtil.sanitizeFilename("../../etc/passwd/../resume.pdf"));
        assertEquals("resume.pdf", FileValidationUtil.sanitizeFilename("..\\..\\resume.pdf"));
    }
}
