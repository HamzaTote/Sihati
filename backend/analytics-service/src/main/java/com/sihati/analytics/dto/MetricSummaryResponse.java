package com.sihati.analytics.dto;

import java.util.List;

public record MetricSummaryResponse(
        List<String> metricNames,
        int totalMetrics
) {
    public static MetricSummaryResponse from(List<String> metricNames) {
        return new MetricSummaryResponse(metricNames, metricNames.size());
    }
}
