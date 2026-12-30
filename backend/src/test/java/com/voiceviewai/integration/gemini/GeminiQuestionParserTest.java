package com.voiceviewai.integration.gemini;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voiceviewai.exception.ExternalServiceException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GeminiQuestionParserTest {

    private final GeminiJsonParser parser = new GeminiJsonParser(new ObjectMapper());

    @Test
    void parsesExactlyFiveValidQuestions() {
        String raw = """
                {
                  "questions": [
                    {"questionText": "Explain JVM memory areas.", "topic": "Core Java", "difficulty": "Fresher"},
                    {"questionText": "How does HashMap handle collisions?", "topic": "Collections", "difficulty": "Fresher"},
                    {"questionText": "What is dependency injection in Spring?", "topic": "Spring Boot", "difficulty": "Fresher"},
                    {"questionText": "Explain REST HTTP status codes.", "topic": "REST APIs", "difficulty": "Fresher"},
                    {"questionText": "How do database indexes improve reads?", "topic": "MySQL", "difficulty": "Fresher"}
                  ]
                }
                """;

        List<GeminiInterviewQuestion> questions = parser.parseInterviewQuestions(raw, 5);

        assertEquals(5, questions.size());
        assertEquals("Core Java", questions.get(0).getTopic());
        assertEquals("How do database indexes improve reads?", questions.get(4).getQuestionText());
    }

    @Test
    void rejectsFewerThanRequestedQuestions() {
        String raw = """
                {
                  "questions": [
                    {"questionText": "Only one question.", "topic": "Java", "difficulty": "Fresher"}
                  ]
                }
                """;

        assertThrows(ExternalServiceException.class, () -> parser.parseInterviewQuestions(raw, 5));
    }

    @Test
    void rejectsBlankQuestionText() {
        String raw = """
                {
                  "questions": [
                    {"questionText": "   ", "topic": "Java", "difficulty": "Fresher"}
                  ]
                }
                """;

        assertThrows(ExternalServiceException.class, () -> parser.parseInterviewQuestions(raw, 1));
    }
}
