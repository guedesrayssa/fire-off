package com.suzano.backend.allocation.entity;

import com.suzano.backend.incident.entity.IncidentEntity;
import com.suzano.backend.resource.entity.ResourceEntity;
import com.suzano.core.enums.AllocationOrigin;
import jakarta.persistence.*;
import com.suzano.backend.auth.entity.UserEntity;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "allocation_decisions")
public class AllocationDecisionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suggestion_id")
    private AllocationSuggestionEntity suggestion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id", nullable = false)
    private IncidentEntity incident;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resource_id", nullable = false)
    private ResourceEntity resource;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(nullable = false, columnDefinition = "allocation_origin")
    private AllocationOrigin origin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "decided_by", nullable = false)
    private UserEntity decidedBy;

    @Column(name = "decided_at", nullable = false, updatable = false)
    private Instant decidedAt;

    public UUID getId() {
        return id;
    }

    public AllocationSuggestionEntity getSuggestion() {
        return suggestion;
    }

    public IncidentEntity getIncident() {
        return incident;
    }

    public ResourceEntity getResource() {
        return resource;
    }

    public AllocationOrigin getOrigin() {
        return origin;
    }

    public UserEntity getDecidedBy() {
        return decidedBy;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setSuggestion(AllocationSuggestionEntity suggestion) {
        this.suggestion = suggestion;
    }

    public void setIncident(IncidentEntity incident) {
        this.incident = incident;
    }

    public void setResource(ResourceEntity resource) {
        this.resource = resource;
    }

    public void setOrigin(AllocationOrigin origin) {
        this.origin = origin;
    }

    public void setDecidedBy(UserEntity decidedBy) {
        this.decidedBy = decidedBy;
    }

    public void setDecidedAt(Instant decidedAt) {
        this.decidedAt = decidedAt;
    }
}
