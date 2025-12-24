package com.sihati.ocr.dto;

import java.util.UUID;

/**
 * Kafka event published when OCR processing fails.
 */
public record OcrFailedEvent(
    UUID documentId,
    String errorMessage
) {}
