package com.sihati.document.dto;

import java.util.Map;

public record DocumentStatsResponse(
    long totalDocuments,
    long documentsThisMonth,
    Map<String, Long> documentsByStatus
) {}
