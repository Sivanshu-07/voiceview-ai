package com.voiceviewai.service;

public interface FileStorageService {

    String storePdf(byte[] pdfBytes, Long userId);

    void deleteFileQuietly(String storedFilePath);
}
