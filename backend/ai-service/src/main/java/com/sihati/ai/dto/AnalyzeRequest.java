package com.sihati.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AnalyzeRequest(
        @NotNull(message = "Document ID is required")
        UUID documentId,

        @NotBlank(message = "Extracted text is required")
        String extractedText
) {}
