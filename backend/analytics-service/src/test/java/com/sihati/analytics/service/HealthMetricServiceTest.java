package com.sihati.analytics.service;

import com.sihati.analytics.entity.HealthMetric;
import com.sihati.analytics.entity.MetricStatus;
import com.sihati.analytics.repository.HealthMetricRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HealthMetricServiceTest {

    @Mock
    private HealthMetricRepository healthMetricRepository;

    @InjectMocks
    private HealthMetricService healthMetricService;

    private UUID userId;
    private Pageable pageable;
    private HealthMetric sampleMetric;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        pageable = PageRequest.of(0, 20);
        
        sampleMetric = new HealthMetric();
        sampleMetric.setId(UUID.randomUUID());
        sampleMetric.setUserId(userId);
        sampleMetric.setMetricName("Hemoglobin");
        sampleMetric.setValue(BigDecimal.valueOf(14.5));
        sampleMetric.setUnit("g/dL");
        sampleMetric.setStatus(MetricStatus.NORMAL);
        sampleMetric.setRecordedDate(LocalDate.now());
    }

    @Test
    void getMetrics_returnsPaginatedResults() {
        // Given
        Page<HealthMetric> expectedPage = new PageImpl<>(List.of(sampleMetric));
        when(healthMetricRepository.findByUserId(userId, pageable)).thenReturn(expectedPage);

        // When
        Page<HealthMetric> result = healthMetricService.getMetrics(userId, null, null, null, pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getMetricName()).isEqualTo("Hemoglobin");
        verify(healthMetricRepository).findByUserId(userId, pageable);
    }

    @Test
    void getMetrics_filtersByMetricName() {
        // Given
        String metricName = "Hemoglobin";
        Page<HealthMetric> expectedPage = new PageImpl<>(List.of(sampleMetric));
        when(healthMetricRepository.findByUserIdAndMetricName(userId, metricName, pageable))
                .thenReturn(expectedPage);

        // When
        Page<HealthMetric> result = healthMetricService.getMetrics(userId, metricName, null, null, pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        verify(healthMetricRepository).findByUserIdAndMetricName(userId, metricName, pageable);
    }

    @Test
    void getMetrics_filtersByDateRange() {
        // Given
        LocalDate startDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now();
        Page<HealthMetric> expectedPage = new PageImpl<>(List.of(sampleMetric));
        when(healthMetricRepository.findByUserIdAndRecordedDateBetween(userId, startDate, endDate, pageable))
                .thenReturn(expectedPage);

        // When
        Page<HealthMetric> result = healthMetricService.getMetrics(userId, null, startDate, endDate, pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        verify(healthMetricRepository).findByUserIdAndRecordedDateBetween(userId, startDate, endDate, pageable);
    }

    @Test
    void getMetrics_combinesMultipleFilters() {
        // Given
        String metricName = "Hemoglobin";
        LocalDate startDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now();
        Page<HealthMetric> expectedPage = new PageImpl<>(List.of(sampleMetric));
        when(healthMetricRepository.findByUserIdAndMetricNameAndRecordedDateBetween(
                userId, metricName, startDate, endDate, pageable))
                .thenReturn(expectedPage);

        // When
        Page<HealthMetric> result = healthMetricService.getMetrics(userId, metricName, startDate, endDate, pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        verify(healthMetricRepository).findByUserIdAndMetricNameAndRecordedDateBetween(
                userId, metricName, startDate, endDate, pageable);
    }

    @Test
    void getMetricSummary_returnsDistinctMetricNames() {
        // Given
        List<String> expectedNames = List.of("Glucose", "Hemoglobin", "Cholesterol");
        when(healthMetricRepository.findDistinctMetricNamesByUserId(userId)).thenReturn(expectedNames);

        // When
        List<String> result = healthMetricService.getMetricSummary(userId);

        // Then
        assertThat(result).containsExactlyElementsOf(expectedNames);
        verify(healthMetricRepository).findDistinctMetricNamesByUserId(userId);
    }

    @Test
    void saveMetric_persistsEntity() {
        // Given
        when(healthMetricRepository.existsByUserIdAndMetricNameAndRecordedDate(any(), any(), any()))
                .thenReturn(false);
        when(healthMetricRepository.save(sampleMetric)).thenReturn(sampleMetric);

        // When
        HealthMetric result = healthMetricService.saveMetric(sampleMetric);

        // Then
        assertThat(result).isEqualTo(sampleMetric);
        verify(healthMetricRepository).save(sampleMetric);
    }

    @Test
    void getMetricTrend_returnsOrderedMetrics() {
        // Given
        String metricName = "Hemoglobin";
        List<HealthMetric> expectedMetrics = List.of(sampleMetric);
        when(healthMetricRepository.findByUserIdAndMetricNameOrderByRecordedDateAsc(userId, metricName))
                .thenReturn(expectedMetrics);

        // When
        List<HealthMetric> result = healthMetricService.getMetricTrend(userId, metricName);

        // Then
        assertThat(result).hasSize(1);
        verify(healthMetricRepository).findByUserIdAndMetricNameOrderByRecordedDateAsc(userId, metricName);
    }
}
