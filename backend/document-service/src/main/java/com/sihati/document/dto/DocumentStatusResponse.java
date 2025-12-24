package com.sihati.document.dto;

import com.sihati.document.entity.DocumentStatus;

import java.util.UUID;

public record DocumentStatusResponse(
    UUID id,
    DocumentStatus status
) {}
