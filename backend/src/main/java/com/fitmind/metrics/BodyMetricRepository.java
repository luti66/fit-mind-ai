package com.fitmind.metrics;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BodyMetricRepository extends JpaRepository<BodyMetric, UUID> {
    List<BodyMetric> findByUserIdOrderByRecordedDateDesc(UUID userId);
}
