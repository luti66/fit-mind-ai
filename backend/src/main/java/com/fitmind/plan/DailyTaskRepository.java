package com.fitmind.plan;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DailyTaskRepository extends JpaRepository<DailyTaskEntity, UUID> {

    List<DailyTaskEntity> findByUserIdAndTaskDateOrderBySortOrderAsc(UUID userId, LocalDate taskDate);

    Optional<DailyTaskEntity> findByIdAndUserId(UUID id, UUID userId);
}
