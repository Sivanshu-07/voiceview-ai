package com.voiceviewai.integration.gemini;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.voiceviewai.config.GeminiProperties;
import com.voiceviewai.exception.ExternalServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Component
public class GeminiClient {

    private static final String API_KEY_HEADER = "x-goog-api-key";
    private static final int MAX_INLINE_AUDIO_BYTES = 14 * 1024 * 1024; // ~19 MB after Base64 encoding

    private final GeminiProperties properties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public GeminiClient(GeminiProperties properties,
                        RestClient.Builder restClientBuilder,
                        ObjectMapper objectMapper) {
        this.properties = properties;
        this.restClient = restClientBuilder.baseUrl(trimTrailingSlash(properties.getBaseUrl())).build();
        this.objectMapper = objectMapper;
    }

    public String generateJson(String systemInstruction, String userPrompt) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            throw new ExternalServiceException(
                    "Google Gemini API key is not configured. Set GEMINI_API_KEY in the backend environment."
            );
        }

        Map<String, Object> requestBody = Map.of(
                "system_instruction", Map.of(
                        "parts", List.of(Map.of("text", systemInstruction))
                ),
                "contents", List.of(
                        Map.of(
                                "role", "user",
                                "parts", List.of(Map.of("text", userPrompt))
                        )
                ),
                "generationConfig", Map.of(
                        "temperature", 0.2,
                        "responseMimeType", "application/json"
                )
        );

        String endpoint = "/models/" + properties.getModel() + ":generateContent";

        try {
            String rawResponse = restClient.post()
                    .uri(endpoint)
                    .header(API_KEY_HEADER, properties.getApiKey().trim())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            return extractCandidateText(rawResponse);
        } catch (RestClientResponseException ex) {
            String bodySnippet = summarizeErrorBody(ex.getResponseBodyAsString());
            log.error("Gemini API error: status={}, details={}", ex.getStatusCode().value(), bodySnippet);
            throw new ExternalServiceException(
                    "Gemini API request failed with HTTP " + ex.getStatusCode().value() + ".",
                    ex
            );
        } catch (RestClientException ex) {
            log.error("Gemini API connection failure: {}", ex.getMessage());
            throw new ExternalServiceException(
                    "Unable to reach Google Gemini API. Please try again later.",
                    ex
            );
        }
    }

    public String transcribeAudio(byte[] audioBytes, String originalFilename) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            throw new ExternalServiceException(
                    "Google Gemini API key is not configured. Set GEMINI_API_KEY in the backend environment."
            );
        }

        if (audioBytes == null || audioBytes.length == 0) {
            throw new ExternalServiceException("Audio payload was empty and could not be transcribed.");
        }

        if (audioBytes.length > MAX_INLINE_AUDIO_BYTES) {
            throw new ExternalServiceException(
                    "Audio file is too large for Gemini inline transcription (max 14 MB)."
            );
        }

        String mimeType = resolveAudioMimeType(originalFilename);
        String base64Audio = Base64.getEncoder().encodeToString(audioBytes);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "role", "user",
                                "parts", List.of(
                                        Map.of(
                                                "text",
                                                "Transcribe the spoken audio accurately word for word. "
                                                        + "Return ONLY the plain text transcript with no markdown, quotes, labels, or extra commentary. "
                                                        + "If no speech is audible, return an empty string."
                                        ),
                                        Map.of(
                                                "inline_data", Map.of(
                                                        "mime_type", mimeType,
                                                        "data", base64Audio
                                                )
                                        )
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "temperature", 0.0
                )
        );

        String endpoint = "/models/" + properties.getModel() + ":generateContent";

        try {
            String rawResponse = restClient.post()
                    .uri(endpoint)
                    .header(API_KEY_HEADER, properties.getApiKey().trim())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            String transcript = extractCandidateText(rawResponse).trim();
            if (transcript.isEmpty()) {
                throw new ExternalServiceException(
                        "No speech could be transcribed from the recording. Please speak clearly and try again."
                );
            }
            return transcript;
        } catch (ExternalServiceException ex) {
            throw ex;
        } catch (RestClientResponseException ex) {
            String bodySnippet = summarizeErrorBody(ex.getResponseBodyAsString());
            log.error("Gemini audio transcription error: status={}, details={}",
                    ex.getStatusCode().value(), bodySnippet);
            throw new ExternalServiceException(
                    "Gemini audio transcription failed with HTTP " + ex.getStatusCode().value() + ".",
                    ex
            );
        } catch (RestClientException ex) {
            log.error("Gemini audio transcription connection failure: {}", ex.getMessage());
            throw new ExternalServiceException(
                    "Unable to reach Google Gemini API for audio transcription. Please try again later.",
                    ex
            );
        }
    }

    static String resolveAudioMimeType(String originalFilename) {
        String name = originalFilename == null ? "" : originalFilename.toLowerCase(Locale.ROOT);
        if (name.endsWith(".wav")) {
            return "audio/wav";
        }
        if (name.endsWith(".mp3") || name.endsWith(".mpeg")) {
            return "audio/mp3";
        }
        if (name.endsWith(".m4a") || name.endsWith(".mp4")) {
            return "audio/mp4";
        }
        if (name.endsWith(".ogg")) {
            return "audio/ogg";
        }
        return "audio/webm";
    }

    private String extractCandidateText(String rawResponse) {
        if (rawResponse == null || rawResponse.isBlank()) {
            throw new ExternalServiceException("Gemini API returned an empty response.");
        }

        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            JsonNode textNode = root.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text");

            if (textNode.isMissingNode() || textNode.asText().isBlank()) {
                throw new ExternalServiceException("Gemini API did not return generated text.");
            }
            return stripMarkdownJsonFence(textNode.asText());
        } catch (ExternalServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ExternalServiceException("Failed to parse Gemini API response envelope.", ex);
        }
    }

    static String stripMarkdownJsonFence(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            int lastFence = trimmed.lastIndexOf("```");
            if (firstNewline > 0 && lastFence > firstNewline) {
                return trimmed.substring(firstNewline + 1, lastFence).trim();
            }
        }
        return trimmed;
    }

    private String trimTrailingSlash(String url) {
        if (url == null) {
            return "";
        }
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    private String summarizeErrorBody(String body) {
        if (body == null || body.isBlank()) {
            return "<empty>";
        }
        String singleLine = body.replaceAll("\\s+", " ").trim();
        return singleLine.length() > 300 ? singleLine.substring(0, 300) + "..." : singleLine;
    }
}
