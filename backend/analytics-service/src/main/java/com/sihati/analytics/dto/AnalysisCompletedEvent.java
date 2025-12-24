package com.sihati.analytics.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AnalysisCompletedEvent(
        UUID documentId,
        UUID userId,
        String summary,
        List<HealthMetricEvent> metrics,
        List<String> suggestedQuestions,
        String disclaimer,
        int tokensUsed
) {
}
