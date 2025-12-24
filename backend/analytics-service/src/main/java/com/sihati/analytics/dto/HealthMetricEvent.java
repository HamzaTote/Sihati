package com.sihati.analytics.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record HealthMetricEvent(
        String name,
        Double value,
        String unit,
        String referenceRange,
        MetricStatus status
) {
}
