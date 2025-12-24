package com.sihati.ai.dto;

import java.util.UUID;

public record AnalysisFailedEvent(
        UUID documentId,
        String errorMessage
) {}
