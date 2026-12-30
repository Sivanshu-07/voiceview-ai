package com.voiceviewai.integration.gemini;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voiceviewai.exception.ExternalServiceException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GeminiJsonParserTest {

    private final GeminiJsonParser parser = new GeminiJsonParser(new ObjectMapper());

    @Test
    void parsesValidStructuredResumeAnalysisJsonIncludingCodeFence() {
        String raw = """
                ```json
                {
                  "overallScore": 78,
                  "technicalSkills": ["REST APIs", "SQL", "Git"],
                  "programmingLanguages": ["Java", "JavaScript"],
                  "frameworks": ["Spring Boot", "React"],
                  "projectsSummary": "Solid full-stack academic projects.",
                  "educationSummary": "B.Tech in Computer Science.",
                  "experienceSummary": "One backend internship listed.",
                  "strengths": ["Clear project architecture"],
                  "weaknesses": ["Limited quantified impact metrics"],
                  "missingKeywords": ["Docker", "Unit Testing"],
                  "improvementSuggestions": ["Add JUnit coverage metrics to project bullets"]
                }
                ```
                """;

        GeminiResumeAnalysisResult result = parser.parseResumeAnalysis(raw);

        assertEquals(78, result.getOverallScore());
        assertEquals(2, result.getProgrammingLanguages().size());
        assertTrue(result.getFrameworks().contains("Spring Boot"));
        assertEquals("Solid full-stack academic projects.", result.getProjectsSummary());
    }

    @Test
    void rejectsOutOfRangeScore() {
        String raw = """
                {
                  "overallScore": 140
                }
                """;

        assertThrows(ExternalServiceException.class, () -> parser.parseResumeAnalysis(raw));
    }

    @Test
    void rejectsMalformedJson() {
        assertThrows(ExternalServiceException.class, () -> parser.parseResumeAnalysis("{invalid json"));
    }
}
