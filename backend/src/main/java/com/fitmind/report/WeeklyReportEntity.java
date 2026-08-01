package com.fitmind.report;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * JPA entity for the weekly_reports table.
 */
@Entity
@Table(name = "weekly_reports")
public class WeeklyReportEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "week_number", nullable = false)
    private int weekNumber;

    @Column(name = "assessment", nullable = false, length = 40)
    private String assessment;

    @Column(name = "consistency", precision = 4, scale = 2)
    private BigDecimal consistency;

    @Column(name = "avg_completion", precision = 5, scale = 1)
    private BigDecimal avgCompletion;

    @Column(name = "headline", length = 240)
    private String headline;

    @Column(name = "report_md", nullable = false, columnDefinition = "TEXT")
    private String reportMd;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "patterns_json", columnDefinition = "JSONB")
    private String patternsJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metrics_json", columnDefinition = "JSONB")
    private String metricsJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected WeeklyReportEntity() {}

    public LocalDate getPeriodStart() { return periodStart; }
    public LocalDate getPeriodEnd() { return periodEnd; }
    public String getAssessment() { return assessment; }
    public BigDecimal getAvgCompletion() { return avgCompletion; }
    public String getHeadline() { return headline; }
}
