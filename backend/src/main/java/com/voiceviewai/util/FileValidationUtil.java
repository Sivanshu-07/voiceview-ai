package com.voiceviewai.util;

import com.voiceviewai.exception.BadRequestException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

public final class FileValidationUtil {

    private static final byte[] PDF_MAGIC_BYTES = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    private static final Set<String> ALLOWED_PDF_MIME_TYPES = Set.of(
            "application/pdf",
            "application/x-pdf",
            "application/octet-stream"
    );
    private static final Set<String> ALLOWED_AUDIO_EXTENSIONS = Set.of(
            ".webm", ".wav", ".mp3", ".m4a", ".ogg", ".mpeg", ".mp4"
    );
    private static final int MAX_FILENAME_LENGTH = 200;

    private FileValidationUtil() {
    }

    public static void validateAudioUpload(MultipartFile file, long maxSizeBytes) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Recorded audio file is empty. Please record your answer again.");
        }

        if (file.getSize() > maxSizeBytes) {
            long maxMb = Math.max(1L, maxSizeBytes / (1024L * 1024L));
            throw new BadRequestException("Audio file size must not exceed " + maxMb + " MB.");
        }

        String sanitizedName = sanitizeFilename(file.getOriginalFilename(), "answer.webm").toLowerCase(Locale.ROOT);
        boolean allowedExtension = ALLOWED_AUDIO_EXTENSIONS.stream().anyMatch(sanitizedName::endsWith);
        if (!allowedExtension) {
            throw new BadRequestException(
                    "Unsupported audio format. Allowed formats: webm, wav, mp3, m4a, ogg, mpeg, mp4."
            );
        }

        String contentType = file.getContentType();
        if (contentType != null && !contentType.isBlank()) {
            String lower = contentType.toLowerCase(Locale.ROOT);
            boolean validMime = lower.startsWith("audio/")
                    || lower.startsWith("video/webm")
                    || lower.equals("video/mp4")
                    || lower.equals("application/octet-stream");
            if (!validMime) {
                throw new BadRequestException("Invalid audio content type.");
            }
        }
    }

    public static void validatePdfResume(MultipartFile file, long maxSizeBytes) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a non-empty PDF file to upload.");
        }

        if (file.getSize() > maxSizeBytes) {
            long maxMb = Math.max(1L, maxSizeBytes / (1024L * 1024L));
            throw new BadRequestException("Resume file size must not exceed " + maxMb + " MB.");
        }

        String sanitizedName = sanitizeFilename(file.getOriginalFilename());
        if (!sanitizedName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new BadRequestException("Only PDF (.pdf) resume files are allowed.");
        }

        String contentType = file.getContentType();
        if (contentType != null && !ALLOWED_PDF_MIME_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new BadRequestException("Invalid file content type. Please upload a valid PDF.");
        }

        verifyPdfHeader(file);
    }

    public static String sanitizeFilename(String originalFilename) {
        return sanitizeFilename(originalFilename, "resume.pdf");
    }

    public static String sanitizeFilename(String originalFilename, String fallbackFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return fallbackFilename;
        }
        String normalized = originalFilename.replace('\\', '/');
        int lastSlash = normalized.lastIndexOf('/');
        String baseName = lastSlash >= 0 ? normalized.substring(lastSlash + 1) : normalized;
        String cleaned = baseName
                .replaceAll("[\\p{Cntrl}]", "")
                .replaceAll("[^a-zA-Z0-9._()\\- ]", "_")
                .trim();

        if (cleaned.isEmpty() || ".".equals(cleaned) || "..".equals(cleaned)) {
            return fallbackFilename;
        }
        if (cleaned.length() > MAX_FILENAME_LENGTH) {
            int dotIndex = cleaned.lastIndexOf('.');
            String ext = (dotIndex > 0 && cleaned.length() - dotIndex <= 10)
                    ? cleaned.substring(dotIndex)
                    : "";
            return cleaned.substring(0, MAX_FILENAME_LENGTH - ext.length()) + ext;
        }
        return cleaned;
    }

    private static void verifyPdfHeader(MultipartFile file) {
        byte[] header = new byte[PDF_MAGIC_BYTES.length];
        try (InputStream inputStream = file.getInputStream()) {
            int bytesRead = inputStream.read(header);
            if (bytesRead < PDF_MAGIC_BYTES.length || !Arrays.equals(header, PDF_MAGIC_BYTES)) {
                throw new BadRequestException("Uploaded file is not a valid PDF document.");
            }
        } catch (IOException ex) {
            throw new BadRequestException("Unable to read uploaded PDF file.");
        }
    }
}
