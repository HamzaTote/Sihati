package com.sihati.ai.dto;

import java.util.List;
import java.util.UUID;

public record AnalysisCompletedEvent(
        UUID documentId,
        UUID userId,
        String summary,
        List<HealthMetric> metrics,
        List<String> suggestedQuestions,
        String disclaimer,
        int tokensUsed
) {
    public static AnalysisCompletedEvent from(UUID documentId, UUID userId, StructuredAnalysisResponse structured, int tokensUsed) {
        return new AnalysisCompletedEvent(
                documentId,
                userId,
                structured.summary(),
                structured.metrics(),
                structured.suggestedQuestions(),
                structured.disclaimer(),
                tokensUsed
        );
    }
}
