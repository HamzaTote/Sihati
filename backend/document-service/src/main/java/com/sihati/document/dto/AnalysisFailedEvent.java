package com.sihati.document.dto;

import java.util.UUID;

public record AnalysisFailedEvent(
    UUID documentId,
    String errorMessage
) {}
