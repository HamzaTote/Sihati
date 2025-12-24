package com.sihati.ai.dto;

import java.util.List;
import java.util.UUID;

public record AnalyzeResponse(
        UUID documentId,
        String summary,
        List<Explanation> explanations,
        List<HealthMetric> metrics,
        List<String> suggestedQuestions,
        String disclaimer,
        int tokensUsed
) {
    public static AnalyzeResponse from(UUID documentId, StructuredAnalysisResponse structured, int tokensUsed) {
        return new AnalyzeResponse(
                documentId,
                structured.summary(),
                structured.explanations(),
                structured.metrics(),
                structured.suggestedQuestions(),
                structured.disclaimer(),
                tokensUsed
        );
    }
}
