package com.sihati.analytics.controller;

import com.sihati.analytics.dto.ApiResponse;
import com.sihati.analytics.dto.HealthMetricResponse;
import com.sihati.analytics.dto.MetricLatestResponse;
import com.sihati.analytics.dto.MetricSummaryResponse;
import com.sihati.analytics.entity.HealthMetric;
import com.sihati.analytics.service.HealthMetricService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final HealthMetricService healthMetricService;

    public AnalyticsController(HealthMetricService healthMetricService) {
        this.healthMetricService = healthMetricService;
    }

    @GetMapping("/metrics")
    public ResponseEntity<ApiResponse<Page<HealthMetricResponse>>> getMetrics(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestParam(required = false) String metricName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "recordedDate"));

        Page<HealthMetric> metrics = healthMetricService.getMetrics(userId, metricName, startDate, endDate, pageable);
        Page<HealthMetricResponse> response = metrics.map(HealthMetricResponse::from);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/metrics/summary")
    public ResponseEntity<ApiResponse<MetricSummaryResponse>> getMetricSummary(
            @RequestHeader("X-User-Id") UUID userId) {

        List<String> metricNames = healthMetricService.getMetricSummary(userId);

        return ResponseEntity.ok(ApiResponse.success(MetricSummaryResponse.from(metricNames)));
    }

    @GetMapping("/metrics/{metricName}/trend")
    public ResponseEntity<ApiResponse<List<HealthMetricResponse>>> getMetricTrend(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable String metricName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<HealthMetric> metrics = healthMetricService.getMetricTrend(userId, metricName, startDate, endDate);
        List<HealthMetricResponse> response = metrics.stream()
                .map(HealthMetricResponse::from)
                .toList();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/metrics/latest")
    public ResponseEntity<ApiResponse<List<MetricLatestResponse>>> getLatestMetrics(
            @RequestHeader("X-User-Id") UUID userId) {

        List<MetricLatestResponse> response = healthMetricService.getLatestMetrics(userId);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/metrics/export")
    public ResponseEntity<ApiResponse<List<HealthMetricResponse>>> exportMetrics(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestParam(required = false) List<String> metricNames,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<HealthMetric> metrics = healthMetricService.getMetricsForExport(userId, metricNames, startDate, endDate);
        List<HealthMetricResponse> response = metrics.stream()
                .map(HealthMetricResponse::from)
                .toList();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

}
