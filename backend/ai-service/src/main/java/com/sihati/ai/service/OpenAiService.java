package com.sihati.ai.service;

import com.sihati.ai.dto.StructuredAnalysisResponse;

public interface OpenAiService {

    /**
     * Analyzes extracted text from a document using OpenAI API.
     *
     * @param extractedText the text extracted from OCR processing
     * @return analysis result containing summary and insights
     */
    AnalysisResult analyzeText(String extractedText);

    record AnalysisResult(
            String summary,
            StructuredAnalysisResponse structuredResponse,
            int promptTokens,
            int completionTokens,
            int totalTokens
    ) {}
}
