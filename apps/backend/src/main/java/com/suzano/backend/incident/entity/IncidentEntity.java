package com.suzano.backend.incident.entity;
import com.suzano.core.enums.IncidentStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;
import org.locationtech.jts.geom.Point;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade JPA que representa um incidente de incendio florestal.
 */
@Entity
@Table(name = "incidents")
public class IncidentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, columnDefinition = "geography(Point,4326)")
    private Point location;

    @Column(name = "risk_factor", nullable = false)
    private Double riskFactor;

    @Column(nullable = false)
    private Integer level;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(nullable = false, columnDefinition = "incident_status")
    private IncidentStatus status = IncidentStatus.OPEN;

    @Column(nullable = false)
    private Boolean confirmed = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "productive_unit_id")
    private SimulacaoProductiveUnitEntity productiveUnit;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "solved_at")
    private Instant solvedAt;

    @Column(name = "estimated_area_hectares")
    private Double estimatedAreaHectares;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "status_history", nullable = false, columnDefinition = "jsonb")
    private String statusHistory = "[]";

    protected IncidentEntity() {
        this.createdAt = Instant.now();
    }

    public IncidentEntity(Point location, Boolean confirmed, UUID createdBy) {
        this.location = location;
        this.confirmed = confirmed;
        this.createdBy = createdBy;
        this.riskFactor = 0.0;
        this.level = 1;
        this.createdAt = Instant.now();
        this.statusHistory = "[]";
    }

    public IncidentEntity(Point location, Double riskFactor, Integer level, Boolean confirmed, UUID createdBy) {
        setRiskFactor(riskFactor);
        setLevel(level);
        this.location = location;
        this.confirmed = confirmed;
        this.createdBy = createdBy;
        this.createdAt = Instant.now();
        this.statusHistory = "[]";
    }

    public UUID getId() {
        return id;
    }

    public Point getLocation() {
        return location;
    }

    public Double getRiskFactor() {
        return riskFactor;
    }

    public Integer getLevel() {
        return level;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public Boolean getConfirmed() {
        return confirmed;
    }

    public SimulacaoProductiveUnitEntity getProductiveUnit() {
        return productiveUnit;
    }

    public UUID getProductiveUnitId() {
        return productiveUnit != null ? productiveUnit.getId() : null;
    }

    public UUID getCreatedBy() {
        return createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getSolvedAt() {
        return solvedAt;
    }

    public Double getEstimatedAreaHectares() {
        return estimatedAreaHectares;
    }

    public String getStatusHistory() {
        return statusHistory;
    }

    public void setLocation(Point location) {
        this.location = location;
    }

    public void setRiskFactor(Double riskFactor) {
        if (riskFactor < 0 || riskFactor > 5) {
            throw new IllegalArgumentException("Fator de risco deve estar entre 0 e 5");
        }
        this.riskFactor = riskFactor;
    }

    public void setLevel(Integer level) {
        if (level < 1 || level > 5) {
            throw new IllegalArgumentException("Nivel deve estar entre 1 e 5");
        }
        this.level = level;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }

    public void setConfirmed(Boolean confirmed) {
        this.confirmed = confirmed;
    }

    public void setProductiveUnit(SimulacaoProductiveUnitEntity productiveUnit) {
        this.productiveUnit = productiveUnit;
    }

    public void setSolvedAt(Instant solvedAt) {
        this.solvedAt = solvedAt;
    }

    public void setEstimatedAreaHectares(Double estimatedAreaHectares) {
        if (estimatedAreaHectares != null && estimatedAreaHectares < 0) {
            throw new IllegalArgumentException("Area estimada deve ser maior ou igual a zero");
        }
        this.estimatedAreaHectares = estimatedAreaHectares;
    }

    public void setStatusHistory(String statusHistory) {
        this.statusHistory = statusHistory == null || statusHistory.isBlank() ? "[]" : statusHistory;
    }

    public boolean isActive() {
        return status.isActive();
    }

    public void solve() {
        if (status == IncidentStatus.SOLVED) {
            throw new IllegalStateException("Incidente ja esta resolvido");
        }
        this.status = IncidentStatus.SOLVED;
        this.solvedAt = Instant.now();
    }

    @Override
    public String toString() {
        return String.format("IncidentEntity[id=%s, level=%d, status=%s, risk=%.2f]",
                id, level, status, riskFactor);
    }
}
