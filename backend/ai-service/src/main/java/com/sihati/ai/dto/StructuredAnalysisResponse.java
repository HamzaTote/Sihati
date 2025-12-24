package com.sihati.ai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StructuredAnalysisResponse(
        String summary,
        List<Explanation> explanations,
        List<HealthMetric> metrics,
        List<String> suggestedQuestions,
        String disclaimer
) {
    public static StructuredAnalysisResponse empty() {
        return new StructuredAnalysisResponse(
                "",
                List.of(),
                List.of(),
                List.of(),
                ""
        );
    }

    public static StructuredAnalysisResponse fallback(String plainTextSummary, String disclaimer) {
        return new StructuredAnalysisResponse(
                plainTextSummary,
                List.of(),
                List.of(),
                List.of("What do these results mean for my health?", "Should I schedule a follow-up appointment?"),
                disclaimer
        );
    }
}
