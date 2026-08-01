package com.fitmind.report;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WeeklyReportRepository extends JpaRepository<WeeklyReportEntity, UUID> {
    List<WeeklyReportEntity> findByUserIdOrderByPeriodEndDesc(UUID userId);
}
