package com.sihati.ai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sihati.ai.dto.AnalyzeRequest;
import com.sihati.ai.dto.StructuredAnalysisResponse;
import com.sihati.ai.service.OpenAiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AiController.class)
class AiControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OpenAiService openAiService;

    @Test
    void analyze_shouldReturnAnalysisResult_whenRequestIsValid() throws Exception {
        UUID documentId = UUID.randomUUID();
        String extractedText = "Patient diagnosis: Type 2 Diabetes";
        String summary = "Document type: Medical diagnosis";
        String disclaimer = "This is not medical advice.";
        int totalTokens = 150;

        StructuredAnalysisResponse structuredResponse = new StructuredAnalysisResponse(
                summary, List.of(), List.of(), List.of("Question?"), disclaimer
        );

        AnalyzeRequest request = new AnalyzeRequest(documentId, extractedText);
        OpenAiService.AnalysisResult result = new OpenAiService.AnalysisResult(summary, structuredResponse, 100, 50, totalTokens);

        when(openAiService.analyzeText(extractedText)).thenReturn(result);

        mockMvc.perform(post("/api/ai/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.documentId").value(documentId.toString()))
                .andExpect(jsonPath("$.data.summary").value(summary))
                .andExpect(jsonPath("$.data.disclaimer").value(disclaimer))
                .andExpect(jsonPath("$.data.tokensUsed").value(totalTokens));
    }

    @Test
    void analyze_shouldReturnBadRequest_whenDocumentIdIsMissing() throws Exception {
        String requestBody = "{\"extractedText\": \"Some text\"}";

        mockMvc.perform(post("/api/ai/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void analyze_shouldReturnBadRequest_whenExtractedTextIsEmpty() throws Exception {
        UUID documentId = UUID.randomUUID();
        AnalyzeRequest request = new AnalyzeRequest(documentId, "");

        mockMvc.perform(post("/api/ai/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void analyze_shouldReturnServerError_whenAnalysisFails() throws Exception {
        UUID documentId = UUID.randomUUID();
        String extractedText = "Some medical text";

        AnalyzeRequest request = new AnalyzeRequest(documentId, extractedText);

        when(openAiService.analyzeText(anyString()))
                .thenThrow(new com.sihati.ai.service.OpenAiServiceImpl.OpenAiException("API error"));

        mockMvc.perform(post("/api/ai/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").exists());
    }
}
