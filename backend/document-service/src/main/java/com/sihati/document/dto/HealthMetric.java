package com.sihati.document.dto;

import java.math.BigDecimal;

public record HealthMetric(
    String name,
    BigDecimal value,
    String unit,
    String referenceRange,
    MetricStatus status
) {}
