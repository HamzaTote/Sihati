package com.sihati.analytics.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "health_metrics", indexes = {
    @Index(name = "idx_health_metrics_user_metric", columnList = "user_id, metric_name"),
    @Index(name = "idx_health_metrics_trend", columnList = "user_id, metric_name, recorded_date")
})
public class HealthMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "document_id", nullable = false)
    private UUID documentId;

    @Column(name = "metric_name", nullable = false, length = 100)
    private String metricName;

    @Column(name = "value", nullable = false, precision = 10, scale = 3)
    private BigDecimal value;

    @Column(name = "unit", nullable = false, length = 50)
    private String unit;

    @Column(name = "reference_min", precision = 10, scale = 3)
    private BigDecimal referenceMin;

    @Column(name = "reference_max", precision = 10, scale = 3)
    private BigDecimal referenceMax;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MetricStatus status;

    @Column(name = "recorded_date", nullable = false)
    private LocalDate recordedDate;

    @Column(name = "created_at")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getDocumentId() {
        return documentId;
    }

    public void setDocumentId(UUID documentId) {
        this.documentId = documentId;
    }

    public String getMetricName() {
        return metricName;
    }

    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getReferenceMin() {
        return referenceMin;
    }

    public void setReferenceMin(BigDecimal referenceMin) {
        this.referenceMin = referenceMin;
    }

    public BigDecimal getReferenceMax() {
        return referenceMax;
    }

    public void setReferenceMax(BigDecimal referenceMax) {
        this.referenceMax = referenceMax;
    }

    public MetricStatus getStatus() {
        return status;
    }

    public void setStatus(MetricStatus status) {
        this.status = status;
    }

    public LocalDate getRecordedDate() {
        return recordedDate;
    }

    public void setRecordedDate(LocalDate recordedDate) {
        this.recordedDate = recordedDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
