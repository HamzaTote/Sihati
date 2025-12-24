package com.sihati.analytics.listener;

import com.sihati.analytics.dto.AnalysisCompletedEvent;
import com.sihati.analytics.dto.HealthMetricEvent;
import com.sihati.analytics.entity.HealthMetric;
import com.sihati.analytics.entity.MetricStatus;
import com.sihati.analytics.repository.HealthMetricRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class AnalysisEventListener {

    private static final Logger logger = LoggerFactory.getLogger(AnalysisEventListener.class);
    private static final Pattern REFERENCE_RANGE_PATTERN = Pattern.compile("([\\d.]+)\\s*-\\s*([\\d.]+)");

    private final HealthMetricRepository healthMetricRepository;

    public AnalysisEventListener(HealthMetricRepository healthMetricRepository) {
        this.healthMetricRepository = healthMetricRepository;
    }

    @KafkaListener(
            topics = "analysis.completed",
            groupId = "analytics-service-group",
            containerFactory = "analysisCompletedKafkaListenerContainerFactory"
    )
    @Transactional
    public void handleAnalysisCompleted(AnalysisCompletedEvent event) {
        logger.info("Received analysis.completed event for document: {}", event.documentId());

        if (event.metrics() == null || event.metrics().isEmpty()) {
            logger.info("No metrics to process for document: {}", event.documentId());
            return;
        }

        LocalDate recordedDate = LocalDate.now();

        for (HealthMetricEvent metricEvent : event.metrics()) {
            try {
                processMetric(event, metricEvent, recordedDate);
            } catch (Exception e) {
                logger.error("Error processing metric {} for document {}: {}",
                        metricEvent.name(), event.documentId(), e.getMessage());
            }
        }

        logger.info("Processed {} metrics for document: {}", event.metrics().size(), event.documentId());
    }

    private void processMetric(AnalysisCompletedEvent event, HealthMetricEvent metricEvent, LocalDate recordedDate) {
        // Check for duplicates
        boolean isDuplicate = healthMetricRepository.existsByUserIdAndMetricNameAndRecordedDate(
                event.userId(), metricEvent.name(), recordedDate);

        if (isDuplicate) {
            logger.warn("Duplicate metric detected: {} for user {} on date {}",
                    metricEvent.name(), event.userId(), recordedDate);
        }

        HealthMetric healthMetric = new HealthMetric();
        healthMetric.setUserId(event.userId());
        healthMetric.setDocumentId(event.documentId());
        healthMetric.setMetricName(metricEvent.name());
        healthMetric.setValue(metricEvent.value() != null ? BigDecimal.valueOf(metricEvent.value()) : BigDecimal.ZERO);
        healthMetric.setUnit(metricEvent.unit() != null ? metricEvent.unit() : "");
        healthMetric.setStatus(convertStatus(metricEvent.status()));
        healthMetric.setRecordedDate(recordedDate);

        // Parse reference range
        parseReferenceRange(metricEvent.referenceRange(), healthMetric);

        healthMetricRepository.save(healthMetric);
        logger.debug("Saved metric: {} = {} {} for user {}",
                metricEvent.name(), metricEvent.value(), metricEvent.unit(), event.userId());
    }

    private MetricStatus convertStatus(com.sihati.analytics.dto.MetricStatus dtoStatus) {
        if (dtoStatus == null) {
            return MetricStatus.NORMAL;
        }
        return switch (dtoStatus) {
            case NORMAL -> MetricStatus.NORMAL;
            case BORDERLINE -> MetricStatus.BORDERLINE;
            case ABNORMAL -> MetricStatus.ABNORMAL;
        };
    }

    private void parseReferenceRange(String referenceRange, HealthMetric healthMetric) {
        if (referenceRange == null || referenceRange.isBlank()) {
            return;
        }

        Matcher matcher = REFERENCE_RANGE_PATTERN.matcher(referenceRange);
        if (matcher.find()) {
            try {
                healthMetric.setReferenceMin(new BigDecimal(matcher.group(1)));
                healthMetric.setReferenceMax(new BigDecimal(matcher.group(2)));
            } catch (NumberFormatException e) {
                logger.debug("Could not parse reference range: {}", referenceRange);
            }
        }
    }
}
