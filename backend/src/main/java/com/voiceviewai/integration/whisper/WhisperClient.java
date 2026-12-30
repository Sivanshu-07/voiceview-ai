package com.voiceviewai.integration.whisper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.voiceviewai.config.WhisperProperties;
import com.voiceviewai.exception.ExternalServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@Component
public class WhisperClient {

    private final WhisperProperties properties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public WhisperClient(WhisperProperties properties,
                         RestClient.Builder restClientBuilder,
                         ObjectMapper objectMapper) {
        this.properties = properties;
        this.restClient = restClientBuilder.baseUrl(trimTrailingSlash(properties.getBaseUrl())).build();
        this.objectMapper = objectMapper;
    }

    public boolean isConfigured() {
        return properties.getApiKey() != null && !properties.getApiKey().isBlank();
    }

    public String transcribe(byte[] audioBytes, String originalFilename) {
        if (!isConfigured()) {
            throw new ExternalServiceException(
                    "OpenAI Whisper API key is not configured. Set OPENAI_API_KEY in the backend environment."
            );
        }

        if (audioBytes == null || audioBytes.length == 0) {
            throw new ExternalServiceException("Audio payload was empty and could not be transcribed.");
        }

        final String safeFilename = (originalFilename == null || originalFilename.isBlank())
                ? "answer.webm"
                : originalFilename;

        ByteArrayResource fileResource = new ByteArrayResource(audioBytes) {
            @Override
            public String getFilename() {
                return safeFilename;
            }
        };

        MultiValueMap<String, Object> multipartBody = new LinkedMultiValueMap<>();
        multipartBody.add("file", fileResource);
        multipartBody.add("model", properties.getModel());
        multipartBody.add("response_format", "json");
        multipartBody.add("language", "en");

        try {
            String rawResponse = restClient.post()
                    .uri("/audio/transcriptions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey().trim())
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(multipartBody)
                    .retrieve()
                    .body(String.class);

            return extractTranscript(rawResponse);
        } catch (RestClientResponseException ex) {
            String bodySnippet = summarizeErrorBody(ex.getResponseBodyAsString());
            log.error("Whisper API error: status={}, details={}", ex.getStatusCode().value(), bodySnippet);
            throw new ExternalServiceException(
                    "OpenAI Whisper transcription failed with HTTP " + ex.getStatusCode().value() + ".",
                    ex
            );
        } catch (RestClientException ex) {
            log.error("Whisper API connection failure: {}", ex.getMessage());
            throw new ExternalServiceException(
                    "Unable to reach OpenAI Whisper API. Please try again later.",
                    ex
            );
        }
    }

    private String extractTranscript(String rawResponse) {
        if (rawResponse == null || rawResponse.isBlank()) {
            throw new ExternalServiceException("Whisper API returned an empty response.");
        }
        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            String text = root.path("text").asText("").trim();
            if (text.isEmpty()) {
                throw new ExternalServiceException(
                        "No speech could be transcribed from the recording. Please speak clearly and try again."
                );
            }
            return text;
        } catch (ExternalServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ExternalServiceException("Failed to parse Whisper API response.", ex);
        }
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
