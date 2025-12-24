package com.sihati.analytics.controller;

import com.sihati.analytics.entity.HealthMetric;
import com.sihati.analytics.entity.MetricStatus;
import com.sihati.analytics.service.HealthMetricService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AnalyticsController.class)
class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HealthMetricService healthMetricService;

    private UUID userId;
    private HealthMetric sampleMetric;

    @BeforeEach
    void setUp() {
        userId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        
        sampleMetric = new HealthMetric();
        sampleMetric.setId(UUID.randomUUID());
        sampleMetric.setUserId(userId);
        sampleMetric.setDocumentId(UUID.randomUUID());
        sampleMetric.setMetricName("Hemoglobin");
        sampleMetric.setValue(BigDecimal.valueOf(14.5));
        sampleMetric.setUnit("g/dL");
        sampleMetric.setReferenceMin(BigDecimal.valueOf(12.0));
        sampleMetric.setReferenceMax(BigDecimal.valueOf(17.5));
        sampleMetric.setStatus(MetricStatus.NORMAL);
        sampleMetric.setRecordedDate(LocalDate.now());
    }

    @Test
    @WithMockUser(username = "550e8400-e29b-41d4-a716-446655440000")
    void getMetrics_returns200WithMetrics() throws Exception {
        // Given
        when(healthMetricService.getMetrics(eq(userId), any(), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(sampleMetric)));

        // When/Then
        mockMvc.perform(get("/api/analytics/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].metricName").value("Hemoglobin"));
    }

    @Test
    @WithMockUser(username = "550e8400-e29b-41d4-a716-446655440000")
    void getMetrics_withQueryParameters() throws Exception {
        // Given
        when(healthMetricService.getMetrics(eq(userId), eq("Hemoglobin"), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(sampleMetric)));

        // When/Then
        mockMvc.perform(get("/api/analytics/metrics")
                        .param("metricName", "Hemoglobin")
                        .param("startDate", "2024-01-01")
                        .param("endDate", "2024-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser(username = "550e8400-e29b-41d4-a716-446655440000")
    void getMetricSummary_returnsMetricNames() throws Exception {
        // Given
        when(healthMetricService.getMetricSummary(userId))
                .thenReturn(List.of("Hemoglobin", "Glucose", "Cholesterol"));

        // When/Then
        mockMvc.perform(get("/api/analytics/metrics/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.metricNames[0]").value("Hemoglobin"))
                .andExpect(jsonPath("$.data.totalMetrics").value(3));
    }

    @Test
    @WithMockUser(username = "550e8400-e29b-41d4-a716-446655440000")
    void getMetricTrend_returnsTrendData() throws Exception {
        // Given
        when(healthMetricService.getMetricTrend(userId, "Hemoglobin"))
                .thenReturn(List.of(sampleMetric));

        // When/Then
        mockMvc.perform(get("/api/analytics/metrics/Hemoglobin/trend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].metricName").value("Hemoglobin"));
    }

    @Test
    void getMetrics_requiresAuthentication() throws Exception {
        // When/Then - without authentication should return 401
        mockMvc.perform(get("/api/analytics/metrics"))
                .andExpect(status().isUnauthorized());
    }
}
