package com.voiceviewai.util;

import com.voiceviewai.exception.BadRequestException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class PdfTextExtractorTest {

    private final PdfTextExtractor extractor = new PdfTextExtractor();

    @Test
    void extractsTextFromGeneratedPdf() throws IOException {
        byte[] pdfBytes = buildSinglePagePdf("Java Developer with Spring Boot and MySQL experience.");

        String extracted = extractor.extractText(pdfBytes);

        assertTrue(extracted.contains("Java Developer"));
        assertTrue(extracted.contains("Spring Boot"));
        assertTrue(extracted.contains("MySQL"));
    }

    @Test
    void rejectsNonPdfBytes() {
        byte[] invalid = "not a real pdf document".getBytes(StandardCharsets.UTF_8);

        assertThrows(BadRequestException.class, () -> extractor.extractText(invalid));
    }

    private byte[] buildSinglePagePdf(String text) throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                contentStream.newLineAtOffset(50, 700);
                contentStream.showText(text);
                contentStream.endText();
            }

            document.save(output);
            return output.toByteArray();
        }
    }
}
