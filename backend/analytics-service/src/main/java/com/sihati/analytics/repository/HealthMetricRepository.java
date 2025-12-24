package com.sihati.analytics.repository;

import com.sihati.analytics.entity.HealthMetric;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface HealthMetricRepository extends JpaRepository<HealthMetric, UUID> {

    Page<HealthMetric> findByUserId(UUID userId, Pageable pageable);

    Page<HealthMetric> findByUserIdAndMetricName(UUID userId, String metricName, Pageable pageable);

    Page<HealthMetric> findByUserIdAndRecordedDateBetween(
            UUID userId, LocalDate startDate, LocalDate endDate, Pageable pageable);

    Page<HealthMetric> findByUserIdAndMetricNameAndRecordedDateBetween(
            UUID userId, String metricName, LocalDate startDate, LocalDate endDate, Pageable pageable);

    @Query("SELECT DISTINCT h.metricName FROM HealthMetric h WHERE h.userId = :userId ORDER BY h.metricName")
    List<String> findDistinctMetricNamesByUserId(@Param("userId") UUID userId);

    boolean existsByUserIdAndMetricNameAndRecordedDate(UUID userId, String metricName, LocalDate recordedDate);

    List<HealthMetric> findByUserIdAndMetricNameOrderByRecordedDateAsc(UUID userId, String metricName);

    List<HealthMetric> findByUserIdAndMetricNameAndRecordedDateBetweenOrderByRecordedDateAsc(
            UUID userId, String metricName, LocalDate startDate, LocalDate endDate);

    List<HealthMetric> findTop2ByUserIdAndMetricNameOrderByRecordedDateDesc(UUID userId, String metricName);

    List<HealthMetric> findByUserIdOrderByRecordedDateDesc(UUID userId);

    List<HealthMetric> findByUserIdAndRecordedDateBetweenOrderByRecordedDateDesc(
            UUID userId, LocalDate startDate, LocalDate endDate);

    List<HealthMetric> findByUserIdAndMetricNameInOrderByRecordedDateDesc(UUID userId, List<String> metricNames);

    List<HealthMetric> findByUserIdAndMetricNameInAndRecordedDateBetweenOrderByRecordedDateDesc(
            UUID userId, List<String> metricNames, LocalDate startDate, LocalDate endDate);
}
