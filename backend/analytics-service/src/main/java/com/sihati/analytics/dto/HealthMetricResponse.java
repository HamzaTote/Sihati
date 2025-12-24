package com.sihati.analytics.dto;

import com.sihati.analytics.entity.HealthMetric;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record HealthMetricResponse(
        UUID id,
        String metricName,
        BigDecimal value,
        String unit,
        BigDecimal referenceMin,
        BigDecimal referenceMax,
        String status,
        LocalDate recordedDate,
        UUID documentId
) {
    public static HealthMetricResponse from(HealthMetric entity) {
        return new HealthMetricResponse(
                entity.getId(),
                entity.getMetricName(),
                entity.getValue(),
                entity.getUnit(),
                entity.getReferenceMin(),
                entity.getReferenceMax(),
                entity.getStatus().name(),
                entity.getRecordedDate(),
                entity.getDocumentId()
        );
    }
}
