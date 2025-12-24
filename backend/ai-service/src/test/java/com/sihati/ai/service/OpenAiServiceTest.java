package com.sihati.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sihati.ai.config.OpenAiProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OpenAiServiceTest {

    @Mock
    private RestTemplate openAiRestTemplate;

    private OpenAiProperties openAiProperties;
    private DocumentTypeDetector documentTypeDetector;
    private ObjectMapper objectMapper;
    private OpenAiServiceImpl openAiService;

    @BeforeEach
    void setUp() {
        openAiProperties = new OpenAiProperties();
        openAiProperties.setApiKey("test-api-key");
        openAiProperties.setBaseUrl("https://api.openai.com/v1");
        openAiProperties.setModel("gpt-4o-mini");
        
        documentTypeDetector = new DocumentTypeDetector();
        objectMapper = new ObjectMapper();

        openAiService = new OpenAiServiceImpl(openAiRestTemplate, openAiProperties, documentTypeDetector, objectMapper);
    }

    @Test
    void analyzeText_shouldReturnAnalysisResult_whenApiCallSucceeds() {
        String extractedText = "Patient diagnosis: Type 2 Diabetes";
        String expectedSummary = "This is a medical document with diabetes diagnosis.";

        Map<String, Object> responseBody = createStructuredSuccessResponse(expectedSummary, 100, 50, 150);
        when(openAiRestTemplate.postForEntity(
                eq(openAiProperties.getChatCompletionsUrl()),
                any(HttpEntity.class),
                eq(Map.class)
        )).thenReturn(new ResponseEntity<>(responseBody, HttpStatus.OK));

        OpenAiService.AnalysisResult result = openAiService.analyzeText(extractedText);

        assertNotNull(result);
        assertEquals(expectedSummary, result.summary());
        assertNotNull(result.structuredResponse());
        assertEquals(100, result.promptTokens());
        assertEquals(50, result.completionTokens());
        assertEquals(150, result.totalTokens());

        verify(openAiRestTemplate).postForEntity(
                eq(openAiProperties.getChatCompletionsUrl()),
                any(HttpEntity.class),
                eq(Map.class)
        );
    }

    @Test
    void analyzeText_shouldThrowException_whenRateLimitExceeded() {
        String extractedText = "Test text";

        when(openAiRestTemplate.postForEntity(
                eq(openAiProperties.getChatCompletionsUrl()),
                any(HttpEntity.class),
                eq(Map.class)
        )).thenThrow(HttpClientErrorException.create(
                HttpStatus.TOO_MANY_REQUESTS,
                "Too Many Requests",
                null,
                null,
                null
        ));

        assertThrows(HttpClientErrorException.TooManyRequests.class, () -> {
            openAiService.analyzeText(extractedText);
        });
    }

    @Test
    void analyzeText_shouldThrowOpenAiException_whenApiReturnsError() {
        String extractedText = "Test text";

        when(openAiRestTemplate.postForEntity(
                eq(openAiProperties.getChatCompletionsUrl()),
                any(HttpEntity.class),
                eq(Map.class)
        )).thenThrow(HttpClientErrorException.create(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                null,
                "Invalid request".getBytes(),
                null
        ));

        OpenAiServiceImpl.OpenAiException exception = assertThrows(
                OpenAiServiceImpl.OpenAiException.class,
                () -> openAiService.analyzeText(extractedText)
        );

        assertTrue(exception.getMessage().contains("OpenAI API error"));
    }

    @Test
    void analyzeText_shouldThrowOpenAiException_whenNoChoicesInResponse() {
        String extractedText = "Test text";

        Map<String, Object> responseBody = Map.of(
                "choices", List.of(),
                "usage", Map.of("prompt_tokens", 10, "completion_tokens", 5, "total_tokens", 15)
        );

        when(openAiRestTemplate.postForEntity(
                eq(openAiProperties.getChatCompletionsUrl()),
                any(HttpEntity.class),
                eq(Map.class)
        )).thenReturn(new ResponseEntity<>(responseBody, HttpStatus.OK));

        OpenAiServiceImpl.OpenAiException exception = assertThrows(
                OpenAiServiceImpl.OpenAiException.class,
                () -> openAiService.analyzeText(extractedText)
        );

        assertEquals("No choices in OpenAI response", exception.getMessage());
    }

    @Test
    void analyzeText_shouldLogTokenUsage() {
        String extractedText = "Test medical document";
        int promptTokens = 200;
        int completionTokens = 100;
        int totalTokens = 300;

        Map<String, Object> responseBody = createStructuredSuccessResponse("Summary", promptTokens, completionTokens, totalTokens);
        when(openAiRestTemplate.postForEntity(
                eq(openAiProperties.getChatCompletionsUrl()),
                any(HttpEntity.class),
                eq(Map.class)
        )).thenReturn(new ResponseEntity<>(responseBody, HttpStatus.OK));

        OpenAiService.AnalysisResult result = openAiService.analyzeText(extractedText);

        assertEquals(promptTokens, result.promptTokens());
        assertEquals(completionTokens, result.completionTokens());
        assertEquals(totalTokens, result.totalTokens());
    }

    @Test
    void analyzeText_shouldUseFallbackForMalformedJson() {
        String extractedText = "Test medical document";
        String malformedJson = "This is not valid JSON at all";

        Map<String, Object> responseBody = Map.of(
                "choices", List.of(
                        Map.of("message", Map.of("content", malformedJson))
                ),
                "usage", Map.of(
                        "prompt_tokens", 100,
                        "completion_tokens", 50,
                        "total_tokens", 150
                )
        );
        when(openAiRestTemplate.postForEntity(
                eq(openAiProperties.getChatCompletionsUrl()),
                any(HttpEntity.class),
                eq(Map.class)
        )).thenReturn(new ResponseEntity<>(responseBody, HttpStatus.OK));

        OpenAiService.AnalysisResult result = openAiService.analyzeText(extractedText);

        assertNotNull(result);
        assertNotNull(result.structuredResponse());
        assertEquals(malformedJson, result.structuredResponse().summary());
    }

    private Map<String, Object> createStructuredSuccessResponse(String summary, int promptTokens, int completionTokens, int totalTokens) {
        String jsonContent = """
                {
                  "summary": "%s",
                  "explanations": [],
                  "metrics": [],
                  "suggestedQuestions": ["What should I ask my doctor?"],
                  "disclaimer": "This is not medical advice."
                }
                """.formatted(summary);
        
        return Map.of(
                "choices", List.of(
                        Map.of("message", Map.of("content", jsonContent))
                ),
                "usage", Map.of(
                        "prompt_tokens", promptTokens,
                        "completion_tokens", completionTokens,
                        "total_tokens", totalTokens
                )
        );
    }
}
