package com.fitmind.metrics;

import com.fitmind.metrics.HealthMetricModels.HealthSummary;
import com.fitmind.metrics.HealthMetricModels.MetricPoint;
import com.fitmind.plan.DailyTaskEntity;
import com.fitmind.plan.DailyTaskRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Health metric service backed by real database tables
 * (user_profiles + body_metrics + daily_tasks). No demo data.
 */
@Service
public class HealthMetricService {

    private final UserProfileRepository profileRepository;
    private final BodyMetricRepository bodyMetricRepository;
    private final DailyTaskRepository taskRepository;
    private final BmiCalculator bmiCalculator;
    private final UUID defaultUserId;

    public HealthMetricService(UserProfileRepository profileRepository,
                               BodyMetricRepository bodyMetricRepository,
                               DailyTaskRepository taskRepository,
                               BmiCalculator bmiCalculator,
                               UUID defaultUserId) {
        this.profileRepository = profileRepository;
        this.bodyMetricRepository = bodyMetricRepository;
        this.taskRepository = taskRepository;
        this.bmiCalculator = bmiCalculator;
        this.defaultUserId = defaultUserId;
    }

    public HealthSummary summary() {
        UserProfile profile = profileRepository.findByUserId(defaultUserId).orElse(null);
        List<BodyMetric> metrics = bodyMetricRepository.findByUserIdOrderByRecordedDateDesc(defaultUserId);

        int height = profile != null ? profile.getHeightCm() : 174;
        BigDecimal weight = metrics.isEmpty()
                ? (profile != null ? profile.getInitialWeightKg() : BigDecimal.ZERO)
                : metrics.get(0).getWeightKg();
        BigDecimal bmi = (!metrics.isEmpty() && metrics.get(0).getBmi() != null)
                ? metrics.get(0).getBmi()
                : bmiCalculator.calculate(height, weight);

        LocalDate today = LocalDate.now();
        List<DailyTaskEntity> tasks =
                taskRepository.findByUserIdAndTaskDateOrderBySortOrderAsc(defaultUserId, today);
        long done = tasks.stream().filter(t -> "done".equals(t.getStatus())).count();
        int completionRate = tasks.isEmpty() ? 0 : (int) Math.round(done * 100.0 / tasks.size());

        List<MetricPoint> weightTrend = new ArrayList<>();
        List<BodyMetric> window = metrics.size() > 7 ? metrics.subList(0, 7) : metrics;
        for (int i = window.size() - 1; i >= 0; i--) {
            BodyMetric m = window.get(i);
            weightTrend.add(new MetricPoint(m.getRecordedDate(), m.getWeightKg()));
        }

        return new HealthSummary(height, weight, bmi, completionRate,
                weightTrend, Collections.emptyList());
    }
}
