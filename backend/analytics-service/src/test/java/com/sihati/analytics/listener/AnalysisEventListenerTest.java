package com.sihati.analytics.listener;

import com.sihati.analytics.dto.AnalysisCompletedEvent;
import com.sihati.analytics.dto.HealthMetricEvent;
import com.sihati.analytics.dto.MetricStatus;
import com.sihati.analytics.entity.HealthMetric;
import com.sihati.analytics.repository.HealthMetricRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalysisEventListenerTest {

    @Mock
    private HealthMetricRepository healthMetricRepository;

    @InjectMocks
    private AnalysisEventListener listener;

    @Captor
    private ArgumentCaptor<HealthMetric> metricCaptor;

    private UUID documentId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        documentId = UUID.randomUUID();
        userId = UUID.randomUUID();
    }

    @Test
    void handleAnalysisCompleted_savesAllMetrics() {
        // Given
        List<HealthMetricEvent> metrics = List.of(
                new HealthMetricEvent("Hemoglobin", 14.5, "g/dL", "12.0 - 17.5", MetricStatus.NORMAL),
                new HealthMetricEvent("Glucose", 95.0, "mg/dL", "70 - 100", MetricStatus.NORMAL)
        );
        AnalysisCompletedEvent event = new AnalysisCompletedEvent(
                documentId, userId, "Summary", metrics, List.of(), "Disclaimer", 100);

        when(healthMetricRepository.existsByUserIdAndMetricNameAndRecordedDate(any(), any(), any()))
                .thenReturn(false);
        when(healthMetricRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // When
        listener.handleAnalysisCompleted(event);

        // Then
        verify(healthMetricRepository, times(2)).save(metricCaptor.capture());
        List<HealthMetric> savedMetrics = metricCaptor.getAllValues();
        
        assertThat(savedMetrics).hasSize(2);
        assertThat(savedMetrics.get(0).getMetricName()).isEqualTo("Hemoglobin");
        assertThat(savedMetrics.get(1).getMetricName()).isEqualTo("Glucose");
    }

    @Test
    void handleAnalysisCompleted_savesMetricAsSeparateEntity() {
        // Given
        HealthMetricEvent metricEvent = new HealthMetricEvent(
                "Hemoglobin", 14.5, "g/dL", "12.0 - 17.5", MetricStatus.NORMAL);
        AnalysisCompletedEvent event = new AnalysisCompletedEvent(
                documentId, userId, "Summary", List.of(metricEvent), List.of(), "Disclaimer", 100);

        when(healthMetricRepository.existsByUserIdAndMetricNameAndRecordedDate(any(), any(), any()))
                .thenReturn(false);
        when(healthMetricRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // When
        listener.handleAnalysisCompleted(event);

        // Then
        verify(healthMetricRepository).save(metricCaptor.capture());
        HealthMetric saved = metricCaptor.getValue();

        assertThat(saved.getUserId()).isEqualTo(userId);
        assertThat(saved.getDocumentId()).isEqualTo(documentId);
        assertThat(saved.getMetricName()).isEqualTo("Hemoglobin");
        assertThat(saved.getValue()).isEqualByComparingTo(BigDecimal.valueOf(14.5));
        assertThat(saved.getUnit()).isEqualTo("g/dL");
        assertThat(saved.getReferenceMin()).isEqualByComparingTo(BigDecimal.valueOf(12.0));
        assertThat(saved.getReferenceMax()).isEqualByComparingTo(BigDecimal.valueOf(17.5));
        assertThat(saved.getStatus()).isEqualTo(com.sihati.analytics.entity.MetricStatus.NORMAL);
    }

    @Test
    void handleAnalysisCompleted_logsWarningForDuplicate() {
        // Given
        HealthMetricEvent metricEvent = new HealthMetricEvent(
                "Hemoglobin", 14.5, "g/dL", "12.0 - 17.5", MetricStatus.NORMAL);
        AnalysisCompletedEvent event = new AnalysisCompletedEvent(
                documentId, userId, "Summary", List.of(metricEvent), List.of(), "Disclaimer", 100);

        when(healthMetricRepository.existsByUserIdAndMetricNameAndRecordedDate(any(), any(), any()))
                .thenReturn(true);
        when(healthMetricRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // When
        listener.handleAnalysisCompleted(event);

        // Then - still saves even with duplicate warning
        verify(healthMetricRepository).save(any());
    }

    @Test
    void handleAnalysisCompleted_handlesEmptyMetricsArray() {
        // Given
        AnalysisCompletedEvent event = new AnalysisCompletedEvent(
                documentId, userId, "Summary", List.of(), List.of(), "Disclaimer", 100);

        // When
        listener.handleAnalysisCompleted(event);

        // Then
        verify(healthMetricRepository, never()).save(any());
    }

    @Test
    void handleAnalysisCompleted_handlesNullMetricsArray() {
        // Given
        AnalysisCompletedEvent event = new AnalysisCompletedEvent(
                documentId, userId, "Summary", null, List.of(), "Disclaimer", 100);

        // When
        listener.handleAnalysisCompleted(event);

        // Then
        verify(healthMetricRepository, never()).save(any());
    }

    @Test
    void handleAnalysisCompleted_handlesNullValuesInMetric() {
        // Given
        HealthMetricEvent metricEvent = new HealthMetricEvent(
                "Test", null, null, null, null);
        AnalysisCompletedEvent event = new AnalysisCompletedEvent(
                documentId, userId, "Summary", List.of(metricEvent), List.of(), "Disclaimer", 100);

        when(healthMetricRepository.existsByUserIdAndMetricNameAndRecordedDate(any(), any(), any()))
                .thenReturn(false);
        when(healthMetricRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // When
        listener.handleAnalysisCompleted(event);

        // Then
        verify(healthMetricRepository).save(metricCaptor.capture());
        HealthMetric saved = metricCaptor.getValue();
        
        assertThat(saved.getValue()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(saved.getUnit()).isEmpty();
        assertThat(saved.getStatus()).isEqualTo(com.sihati.analytics.entity.MetricStatus.NORMAL);
    }
}
