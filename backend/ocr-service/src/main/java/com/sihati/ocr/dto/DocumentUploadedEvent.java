package com.sihati.ocr.dto;

import java.util.UUID;

/**
 * Kafka event received when a document is uploaded.
 */
public record DocumentUploadedEvent(
    UUID documentId,
    UUID userId,
    String filePath,
    String fileType
) {}
