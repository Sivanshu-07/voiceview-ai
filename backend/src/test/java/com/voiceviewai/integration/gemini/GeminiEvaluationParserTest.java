package com.voiceviewai.integration.gemini;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voiceviewai.exception.ExternalServiceException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GeminiEvaluationParserTest {

    private final GeminiJsonParser parser = new GeminiJsonParser(new ObjectMapper());

    @Test
    void parsesAnswerEvaluationRubricScores() {
        String raw = """
                {
                  "technicalAccuracyScore": 84,
                  "relevanceScore": 90,
                  "completenessScore": 75,
                  "clarityScore": 82,
                  "topicUnderstandingScore": 80,
                  "questionScore": 82,
                  "feedback": "Accurate explanation of HashMap buckets. Mention load factor resizing for completeness."
                }
                """;

        GeminiAnswerEvaluationResult result = parser.parseAnswerEvaluation(raw);

        assertEquals(84, result.getTechnicalAccuracyScore());
        assertEquals(82, result.getQuestionScore());
        assertTrue(result.getFeedback().contains("HashMap"));
    }

    @Test
    void rejectsOutOfRangeAnswerScore() {
        String raw = """
                {
                  "technicalAccuracyScore": 120,
                  "relevanceScore": 90,
                  "completenessScore": 75,
                  "clarityScore": 82,
                  "topicUnderstandingScore": 80,
                  "questionScore": 82,
                  "feedback": "Invalid score test."
                }
                """;

        assertThrows(ExternalServiceException.class, () -> parser.parseAnswerEvaluation(raw));
    }

    @Test
    void parsesOverallInterviewReport() {
        String raw = """
                {
                  "overallScore": 79,
                  "technicalKnowledgeAssessment": "Good grasp of Java fundamentals.",
                  "answerQualitySummary": "Clear spoken structure.",
                  "strengths": ["Clear communication"],
                  "weaknesses": ["Shallow concurrency depth"],
                  "areasForImprovement": ["Explain trade-offs"],
                  "recommendedTopics": ["Java Concurrency", "SQL Indexing"],
                  "personalizedSuggestions": ["Practice timed system design answers"],
                  "overallSummary": "Ready for fresher backend interviews with targeted practice."
                }
                """;

        GeminiInterviewReportResult report = parser.parseInterviewReport(raw);

        assertEquals(79, report.getOverallScore());
        assertEquals(2, report.getRecommendedTopics().size());
    }
}
