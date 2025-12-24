package com.sihati.ai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record HealthMetric(
        String name,
        Double value,
        String unit,
        String referenceRange,
        MetricStatus status
) {
}
