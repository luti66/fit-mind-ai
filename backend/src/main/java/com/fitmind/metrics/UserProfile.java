package com.fitmind.metrics;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * JPA entity for the user_profiles table.
 */
@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "height_cm", nullable = false)
    private int heightCm;

    @Column(name = "initial_weight_kg", nullable = false, precision = 6, scale = 2)
    private BigDecimal initialWeightKg;

    @Column(name = "occupation", length = 120)
    private String occupation;

    @Column(name = "primary_goal", length = 120)
    private String primaryGoal;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "preferences", columnDefinition = "JSONB")
    private String preferencesJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "risk_flags", columnDefinition = "JSONB")
    private String riskFlagsJson;

    protected UserProfile() {}

    public UUID getUserId() { return userId; }
    public int getHeightCm() { return heightCm; }
    public BigDecimal getInitialWeightKg() { return initialWeightKg; }
    public String getOccupation() { return occupation; }
    public String getPrimaryGoal() { return primaryGoal; }
}
