package com.fitmind.plan;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.UUID;

/**
 * JPA entity for the daily_tasks table.
 */
@Entity
@Table(name = "daily_tasks")
public class DailyTaskEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "task_date", nullable = false)
    private LocalDate taskDate;

    @Column(name = "title", nullable = false, length = 160)
    private String title;

    @Column(name = "task_type", nullable = false, length = 60)
    private String taskType;

    @Column(name = "difficulty", nullable = false)
    private int difficulty;

    @Column(name = "status", nullable = false, length = 40)
    private String status;

    @Column(name = "description", length = 500)
    private String description;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "JSONB")
    private String metadataJson;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected DailyTaskEntity() {}

    public DailyTaskEntity(UUID id, UUID userId, LocalDate taskDate, String title, String taskType,
                           int difficulty, String status, String description, int sortOrder) {
        this.id = id;
        this.userId = userId;
        this.taskDate = taskDate;
        this.title = title;
        this.taskType = taskType;
        this.difficulty = difficulty;
        this.status = status;
        this.description = description;
        this.metadataJson = "{}";
        this.sortOrder = sortOrder;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public LocalDate getTaskDate() { return taskDate; }
    public String getTitle() { return title; }
    public String getTaskType() { return taskType; }
    public int getDifficulty() { return difficulty; }
    public String getStatus() { return status; }
    public String getDescription() { return description; }
    public int getSortOrder() { return sortOrder; }

    public void setStatus(String status) { this.status = status; }
}
