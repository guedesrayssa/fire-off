package com.suzano.backend.incident.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Mapeamento minimo temporario para productive_units enquanto a Task 02 nao estiver no branch.
 */
@Entity
@Table(name = "productive_units")
public class SimulacaoProductiveUnitEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false, columnDefinition = "geography(Point,4326)")
    private org.locationtech.jts.geom.Point location;

    @Column(name = "area_hectares", nullable = false)
    private Double areaHectares;

    public org.locationtech.jts.geom.Point getLocation() {
        return location;
    }

    protected SimulacaoProductiveUnitEntity() {
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public Double getAreaHectares() {
        return areaHectares;
    }
}
