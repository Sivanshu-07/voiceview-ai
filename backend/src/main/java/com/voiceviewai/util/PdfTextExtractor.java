package com.voiceviewai.util;

import com.voiceviewai.exception.BadRequestException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class PdfTextExtractor {

    private static final int MIN_EXTRACTED_CHARS = 20;

    public String extractText(byte[] pdfBytes) {
        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new BadRequestException("Uploaded PDF file is empty.");
        }

        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            if (document.isEncrypted()) {
                throw new BadRequestException(
                        "Password-protected PDFs are not supported. Please upload an unlocked PDF."
                );
            }

            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String rawText = stripper.getText(document);
            String normalizedText = normalizeWhitespace(rawText);

            if (normalizedText.length() < MIN_EXTRACTED_CHARS) {
                throw new BadRequestException(
                        "No readable text could be extracted from this PDF. "
                                + "Please upload a text-based PDF rather than a scanned image."
                );
            }
            return normalizedText;
        } catch (InvalidPasswordException ex) {
            throw new BadRequestException(
                    "Password-protected PDFs are not supported. Please upload an unlocked PDF."
            );
        } catch (BadRequestException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new BadRequestException("Failed to parse PDF document. Ensure the file is not corrupted.");
        }
    }

    private String normalizeWhitespace(String rawText) {
        if (rawText == null) {
            return "";
        }
        return rawText
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .replaceAll("[ \\t]+\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
