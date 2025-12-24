package com.sihati.document.dto;

import com.sihati.document.entity.DocumentStatus;

import java.time.Instant;
import java.util.UUID;

public record DocumentListResponse(
    UUID id,
    String filename,
    String contentType,
    Long fileSize,
    DocumentStatus status,
    Instant createdAt
) {}
