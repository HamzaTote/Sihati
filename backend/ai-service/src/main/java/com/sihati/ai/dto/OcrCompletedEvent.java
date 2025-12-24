package com.sihati.ai.dto;

import java.util.UUID;

public record OcrCompletedEvent(
        UUID documentId,
        UUID userId,
        String extractedText
) {}
