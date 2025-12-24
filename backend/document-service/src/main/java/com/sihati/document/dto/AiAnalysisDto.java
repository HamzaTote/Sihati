package com.sihati.document.dto;

import com.sihati.document.entity.AiAnalysis;

import java.util.List;

public record AiAnalysisDto(
    String summary,
    List<AiAnalysis.Explanation> explanations,
    List<String> suggestedQuestions,
    String disclaimer
) {
    public static AiAnalysisDto from(AiAnalysis entity) {
        return new AiAnalysisDto(
                entity.getSummary(),
                entity.getExplanations(),
                entity.getSuggestedQuestions(),
                entity.getDisclaimer()
        );
    }
}
