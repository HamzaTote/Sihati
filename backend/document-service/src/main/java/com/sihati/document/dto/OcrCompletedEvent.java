package com.sihati.document.dto;

import java.util.UUID;

/**
 * Kafka event received when OCR processing completes successfully.
 */
public record OcrCompletedEvent(
    UUID documentId,
    UUID userId,
    String extractedText
) {}
