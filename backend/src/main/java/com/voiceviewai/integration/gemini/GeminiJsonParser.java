package com.voiceviewai.integration.gemini;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.voiceviewai.exception.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GeminiJsonParser {

    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {};

    private final ObjectMapper objectMapper;

    public GeminiResumeAnalysisResult parseResumeAnalysis(String rawJson) {
        JsonNode root = readJsonRoot(rawJson);

        int overallScore = requireScoreInRange(root, "overallScore");

        return GeminiResumeAnalysisResult.builder()
                .overallScore(overallScore)
                .technicalSkills(readStringList(root, "technicalSkills"))
                .programmingLanguages(readStringList(root, "programmingLanguages"))
                .frameworks(readStringList(root, "frameworks"))
                .projectsSummary(readText(root, "projectsSummary"))
                .educationSummary(readText(root, "educationSummary"))
                .experienceSummary(readText(root, "experienceSummary"))
                .strengths(readStringList(root, "strengths"))
                .weaknesses(readStringList(root, "weaknesses"))
                .missingKeywords(readStringList(root, "missingKeywords"))
                .improvementSuggestions(readStringList(root, "improvementSuggestions"))
                .build();
    }

    public List<GeminiInterviewQuestion> parseInterviewQuestions(String rawJson, int expectedCount) {
        JsonNode root = readJsonRoot(rawJson);
        JsonNode questionsNode = root.path("questions");
        if (!questionsNode.isArray() || questionsNode.size() < expectedCount) {
            throw new ExternalServiceException(
                    "AI returned fewer than " + expectedCount + " interview questions."
            );
        }

        List<GeminiInterviewQuestion> questions = new ArrayList<>();
        for (int i = 0; i < expectedCount; i++) {
            JsonNode item = questionsNode.get(i);
            String questionText = readText(item, "questionText");
            if (questionText.isBlank()) {
                throw new ExternalServiceException("AI returned an empty interview question.");
            }
            String topic = readText(item, "topic");
            String difficulty = readText(item, "difficulty");
            questions.add(GeminiInterviewQuestion.builder()
                    .questionText(questionText)
                    .topic(topic.isEmpty() ? "Technical Fundamentals" : topic)
                    .difficulty(difficulty.isEmpty() ? "Standard" : difficulty)
                    .build());
        }
        return questions;
    }

    public GeminiAnswerEvaluationResult parseAnswerEvaluation(String rawJson) {
        JsonNode root = readJsonRoot(rawJson);
        return GeminiAnswerEvaluationResult.builder()
                .technicalAccuracyScore(requireScoreInRange(root, "technicalAccuracyScore"))
                .relevanceScore(requireScoreInRange(root, "relevanceScore"))
                .completenessScore(requireScoreInRange(root, "completenessScore"))
                .clarityScore(requireScoreInRange(root, "clarityScore"))
                .topicUnderstandingScore(requireScoreInRange(root, "topicUnderstandingScore"))
                .questionScore(requireScoreInRange(root, "questionScore"))
                .feedback(readText(root, "feedback"))
                .build();
    }

    public GeminiInterviewReportResult parseInterviewReport(String rawJson) {
        JsonNode root = readJsonRoot(rawJson);
        return GeminiInterviewReportResult.builder()
                .overallScore(requireScoreInRange(root, "overallScore"))
                .technicalKnowledgeAssessment(readText(root, "technicalKnowledgeAssessment"))
                .answerQualitySummary(readText(root, "answerQualitySummary"))
                .strengths(readStringList(root, "strengths"))
                .weaknesses(readStringList(root, "weaknesses"))
                .areasForImprovement(readStringList(root, "areasForImprovement"))
                .recommendedTopics(readStringList(root, "recommendedTopics"))
                .personalizedSuggestions(readStringList(root, "personalizedSuggestions"))
                .overallSummary(readText(root, "overallSummary"))
                .build();
    }

    public GeminiSkillGapResult parseSkillGapReport(String rawJson) {
        JsonNode root = readJsonRoot(rawJson);
        return GeminiSkillGapResult.builder()
                .matchPercentage(requireScoreInRange(root, "matchPercentage"))
                .existingSkills(readStringList(root, "existingSkills"))
                .missingSkills(readStringList(root, "missingSkills"))
                .skillsToImprove(readStringList(root, "skillsToImprove"))
                .recommendedTechnologies(readStringList(root, "recommendedTechnologies"))
                .learningRoadmap(readStringList(root, "learningRoadmap"))
                .build();
    }

    public JsonNode readJsonRoot(String rawJson) {
        if (rawJson == null || rawJson.isBlank()) {
            throw new ExternalServiceException("AI response content was empty.");
        }
        try {
            String cleaned = GeminiClient.stripMarkdownJsonFence(rawJson);
            return objectMapper.readTree(cleaned);
        } catch (JsonProcessingException ex) {
            throw new ExternalServiceException("AI returned invalid JSON format.", ex);
        }
    }

    public int requireScoreInRange(JsonNode node, String fieldName) {
        JsonNode valueNode = node.path(fieldName);
        if (!valueNode.isNumber()) {
            throw new ExternalServiceException("AI response is missing numeric field: " + fieldName);
        }
        int value = valueNode.asInt();
        if (value < 0 || value > 100) {
            throw new ExternalServiceException("AI score out of valid range (0-100) for field: " + fieldName);
        }
        return value;
    }

    public String readText(JsonNode node, String fieldName) {
        JsonNode valueNode = node.path(fieldName);
        if (valueNode.isMissingNode() || valueNode.isNull()) {
            return "";
        }
        return valueNode.asText().trim();
    }

    public List<String> readStringList(JsonNode node, String fieldName) {
        JsonNode arrayNode = node.path(fieldName);
        if (!arrayNode.isArray()) {
            return Collections.emptyList();
        }
        List<String> items = new ArrayList<>();
        for (JsonNode element : arrayNode) {
            String text = element.asText("").trim();
            if (!text.isEmpty()) {
                items.add(text);
            }
        }
        return items;
    }

    public String toJson(List<String> values) {
        try {
            return objectMapper.writeValueAsString(values != null ? values : Collections.emptyList());
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize list to JSON.", ex);
        }
    }

    public List<String> fromJsonList(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, STRING_LIST_TYPE);
        } catch (JsonProcessingException ex) {
            return Collections.emptyList();
        }
    }
}
