package com.sihati.analytics.service;

import com.sihati.analytics.dto.MetricLatestResponse;
import com.sihati.analytics.entity.HealthMetric;
import com.sihati.analytics.repository.HealthMetricRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class HealthMetricService {

    private static final Logger logger = LoggerFactory.getLogger(HealthMetricService.class);

    private final HealthMetricRepository healthMetricRepository;

    public HealthMetricService(HealthMetricRepository healthMetricRepository) {
        this.healthMetricRepository = healthMetricRepository;
    }

    @Transactional(readOnly = true)
    public Page<HealthMetric> getMetrics(UUID userId, String metricName, LocalDate startDate, 
                                          LocalDate endDate, Pageable pageable) {
        boolean hasMetricName = metricName != null && !metricName.isBlank();
        boolean hasDateRange = startDate != null && endDate != null;

        if (hasMetricName && hasDateRange) {
            return healthMetricRepository.findByUserIdAndMetricNameAndRecordedDateBetween(
                    userId, metricName, startDate, endDate, pageable);
        } else if (hasMetricName) {
            return healthMetricRepository.findByUserIdAndMetricName(userId, metricName, pageable);
        } else if (hasDateRange) {
            return healthMetricRepository.findByUserIdAndRecordedDateBetween(
                    userId, startDate, endDate, pageable);
        } else {
            return healthMetricRepository.findByUserId(userId, pageable);
        }
    }

    @Transactional(readOnly = true)
    public List<String> getMetricSummary(UUID userId) {
        return healthMetricRepository.findDistinctMetricNamesByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<HealthMetric> getMetricTrend(UUID userId, String metricName) {
        return healthMetricRepository.findByUserIdAndMetricNameOrderByRecordedDateAsc(userId, metricName);
    }

    @Transactional(readOnly = true)
    public List<HealthMetric> getMetricTrend(UUID userId, String metricName, LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null) {
            return healthMetricRepository.findByUserIdAndMetricNameAndRecordedDateBetweenOrderByRecordedDateAsc(
                    userId, metricName, startDate, endDate);
        }
        return healthMetricRepository.findByUserIdAndMetricNameOrderByRecordedDateAsc(userId, metricName);
    }

    @Transactional
    public HealthMetric saveMetric(HealthMetric metric) {
        boolean isDuplicate = healthMetricRepository.existsByUserIdAndMetricNameAndRecordedDate(
                metric.getUserId(), metric.getMetricName(), metric.getRecordedDate());

        if (isDuplicate) {
            logger.warn("Duplicate metric detected: {} for user {} on date {}",
                    metric.getMetricName(), metric.getUserId(), metric.getRecordedDate());
        }

        return healthMetricRepository.save(metric);
    }

    @Transactional(readOnly = true)
    public List<MetricLatestResponse> getLatestMetrics(UUID userId) {
        List<String> metricNames = healthMetricRepository.findDistinctMetricNamesByUserId(userId);
        List<MetricLatestResponse> results = new ArrayList<>();

        for (String metricName : metricNames) {
            List<HealthMetric> metrics = healthMetricRepository
                    .findTop2ByUserIdAndMetricNameOrderByRecordedDateDesc(userId, metricName);

            if (!metrics.isEmpty()) {
                HealthMetric latest = metrics.get(0);
                HealthMetric previous = metrics.size() > 1 ? metrics.get(1) : null;

                String trend = calculateTrend(latest, previous);

                results.add(new MetricLatestResponse(
                        latest.getMetricName(),
                        latest.getValue(),
                        latest.getUnit(),
                        latest.getRecordedDate(),
                        latest.getStatus().name(),
                        previous != null ? previous.getValue() : null,
                        trend
                ));
            }
        }

        return results;
    }

    private String calculateTrend(HealthMetric latest, HealthMetric previous) {
        if (previous == null) {
            return "stable";
        }

        BigDecimal diff = latest.getValue().subtract(previous.getValue());
        BigDecimal threshold = previous.getValue().multiply(new BigDecimal("0.01"));

        if (diff.abs().compareTo(threshold) < 0) {
            return "stable";
        }

        if (latest.getStatus().name().equals("NORMAL")) {
            return "stable";
        }

        return diff.compareTo(BigDecimal.ZERO) < 0 ? "improving" : "worsening";
    }

    @Transactional(readOnly = true)
    public List<HealthMetric> getMetricsForExport(UUID userId, List<String> metricNames,
                                                   LocalDate startDate, LocalDate endDate) {
        if (metricNames != null && !metricNames.isEmpty()) {
            if (startDate != null && endDate != null) {
                return healthMetricRepository.findByUserIdAndMetricNameInAndRecordedDateBetweenOrderByRecordedDateDesc(
                        userId, metricNames, startDate, endDate);
            }
            return healthMetricRepository.findByUserIdAndMetricNameInOrderByRecordedDateDesc(userId, metricNames);
        }

        if (startDate != null && endDate != null) {
            return healthMetricRepository.findByUserIdAndRecordedDateBetweenOrderByRecordedDateDesc(
                    userId, startDate, endDate);
        }

        return healthMetricRepository.findByUserIdOrderByRecordedDateDesc(userId);
    }
}
