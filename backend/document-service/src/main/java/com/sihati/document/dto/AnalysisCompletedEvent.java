package com.sihati.document.dto;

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
) {}
