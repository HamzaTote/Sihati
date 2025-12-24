package com.sihati.ai.controller;

import com.sihati.ai.dto.AnalyzeRequest;
import com.sihati.ai.dto.AnalyzeResponse;
import com.sihati.ai.service.OpenAiService;
import com.sihati.ai.service.OpenAiServiceImpl.OpenAiException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@Tag(name = "AI Analysis", description = "AI-powered document analysis endpoints")
public class AiController {

    private static final Logger logger = LoggerFactory.getLogger(AiController.class);

    private final OpenAiService openAiService;

    public AiController(OpenAiService openAiService) {
        this.openAiService = openAiService;
    }

    @PostMapping("/analyze")
    @Operation(summary = "Analyze extracted text", description = "Analyzes extracted text from a document using OpenAI")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Analysis completed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "500", description = "Analysis failed")
    })
    public ResponseEntity<?> analyze(@Valid @RequestBody AnalyzeRequest request) {
        logger.info("Received analysis request for document: {}", request.documentId());

        try {
            OpenAiService.AnalysisResult result = openAiService.analyzeText(request.extractedText());

            AnalyzeResponse response = AnalyzeResponse.from(
                    request.documentId(),
                    result.structuredResponse(),
                    result.totalTokens()
            );

            logger.info("Analysis completed for document: {}", request.documentId());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", response
            ));

        } catch (OpenAiException e) {
            logger.error("Analysis failed for document {}: {}", request.documentId(), e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "Analysis failed: " + e.getMessage()
            ));
        }
    }
}
