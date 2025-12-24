package com.sihati.ocr.dto;

import java.util.UUID;

/**
 * Kafka event published when OCR processing completes successfully.
 */
public record OcrCompletedEvent(
    UUID documentId,
    UUID userId,
    String extractedText
) {}
