package com.sihati.document.dto;

import java.util.UUID;

/**
 * Kafka event published when a document is successfully uploaded.
 */
public record DocumentUploadedEvent(
    UUID documentId,
    UUID userId,
    String filePath,
    String fileType
) {}
