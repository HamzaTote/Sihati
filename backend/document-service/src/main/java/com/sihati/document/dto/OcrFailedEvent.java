package com.sihati.document.dto;

import java.util.UUID;

/**
 * Kafka event received when OCR processing fails.
 */
public record OcrFailedEvent(
    UUID documentId,
    String errorMessage
) {}
