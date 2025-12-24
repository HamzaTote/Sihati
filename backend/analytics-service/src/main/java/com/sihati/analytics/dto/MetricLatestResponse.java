package com.sihati.analytics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MetricLatestResponse(
    String metricName,
    BigDecimal latestValue,
    String unit,
    LocalDate date,
    String status,
    BigDecimal previousValue,
    String trend
) {}
