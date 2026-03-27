package com.suzano.backend.config.entity;

import com.suzano.core.enums.ResourceType;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;

import java.util.UUID;

@Entity
@Table(name = "demand_by_level", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"level", "resource_type"})
})
public class DemandByLevelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private Integer level;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "resource_type", nullable = false, columnDefinition = "resource_type")
    private ResourceType resourceType;

    @Column(nullable = false)
    private Integer quantity;

    protected DemandByLevelEntity() {}

    public DemandByLevelEntity(Integer level, ResourceType resourceType, Integer quantity) {
        this.level = level;
        this.resourceType = resourceType;
        this.quantity = quantity;
    }

    public UUID getId() {
        return id;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public ResourceType getResourceType() {
        return resourceType;
    }

    public void setResourceType(ResourceType resourceType) {
        this.resourceType = resourceType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
