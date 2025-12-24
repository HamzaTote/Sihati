package com.sihati.ai.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sihati.ai.config.OpenAiProperties;
import com.sihati.ai.dto.StructuredAnalysisResponse;
import com.sihati.ai.prompt.MedicalAnalysisPrompt;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OpenAiServiceImpl implements OpenAiService {

    private static final Logger logger = LoggerFactory.getLogger(OpenAiServiceImpl.class);

    private final RestTemplate openAiRestTemplate;
    private final OpenAiProperties openAiProperties;
    private final DocumentTypeDetector documentTypeDetector;
    private final ObjectMapper objectMapper;

    public OpenAiServiceImpl(RestTemplate openAiRestTemplate, 
                             OpenAiProperties openAiProperties,
                             DocumentTypeDetector documentTypeDetector,
                             ObjectMapper objectMapper) {
        this.openAiRestTemplate = openAiRestTemplate;
        this.openAiProperties = openAiProperties;
        this.documentTypeDetector = documentTypeDetector;
        this.objectMapper = objectMapper;
    }

    @Override
    @Retry(name = "openai", fallbackMethod = "analyzeTextFallback")
    public AnalysisResult analyzeText(String extractedText) {
        logger.info("Starting OpenAI analysis for text of length: {}", extractedText.length());

        DocumentTypeDetector.DocumentType docType = documentTypeDetector.detectType(extractedText);
        logger.info("Detected document type: {}", docType);

        Map<String, Object> request = buildRequest(extractedText, docType);
        
        try {
            ResponseEntity<Map> response = openAiRestTemplate.postForEntity(
                    openAiProperties.getChatCompletionsUrl(),
                    new HttpEntity<>(request),
                    Map.class
            );

            return parseResponse(response.getBody());
        } catch (HttpClientErrorException.TooManyRequests e) {
            logger.warn("Rate limit exceeded, will retry: {}", e.getMessage());
            throw e;
        } catch (HttpClientErrorException e) {
            logger.error("OpenAI API error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new OpenAiException("OpenAI API error: " + e.getMessage(), e);
        }
    }

    private Map<String, Object> buildRequest(String extractedText, DocumentTypeDetector.DocumentType docType) {
        String systemPrompt = MedicalAnalysisPrompt.getSystemPromptForDocumentType(docType.name());
        
        Map<String, Object> request = new HashMap<>();
        request.put("model", openAiProperties.getModel());
        request.put("response_format", Map.of("type", "json_object"));
        request.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", "Analyze this medical document:\n\n" + extractedText)
        ));
        
        return request;
    }

    @SuppressWarnings("unchecked")
    private AnalysisResult parseResponse(Map<String, Object> responseBody) {
        List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
        if (choices == null || choices.isEmpty()) {
            throw new OpenAiException("No choices in OpenAI response");
        }

        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        String content = (String) message.get("content");

        Map<String, Object> usage = (Map<String, Object>) responseBody.get("usage");
        int promptTokens = ((Number) usage.get("prompt_tokens")).intValue();
        int completionTokens = ((Number) usage.get("completion_tokens")).intValue();
        int totalTokens = ((Number) usage.get("total_tokens")).intValue();

        logger.info("OpenAI analysis completed. Tokens used - prompt: {}, completion: {}, total: {}",
                promptTokens, completionTokens, totalTokens);

        StructuredAnalysisResponse structuredResponse = parseStructuredResponse(content);
        
        return new AnalysisResult(structuredResponse.summary(), structuredResponse, promptTokens, completionTokens, totalTokens);
    }

    private StructuredAnalysisResponse parseStructuredResponse(String jsonContent) {
        try {
            return objectMapper.readValue(jsonContent, StructuredAnalysisResponse.class);
        } catch (JsonProcessingException e) {
            logger.warn("Failed to parse structured JSON response, using fallback: {}", e.getMessage());
            return StructuredAnalysisResponse.fallback(jsonContent, MedicalAnalysisPrompt.MEDICAL_DISCLAIMER);
        }
    }

    private AnalysisResult analyzeTextFallback(String extractedText, Exception e) {
        logger.error("OpenAI analysis failed after retries: {}", e.getMessage());
        throw new OpenAiException("Analysis failed after retries: " + e.getMessage(), e);
    }

    public static class OpenAiException extends RuntimeException {
        public OpenAiException(String message) {
            super(message);
        }

        public OpenAiException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
