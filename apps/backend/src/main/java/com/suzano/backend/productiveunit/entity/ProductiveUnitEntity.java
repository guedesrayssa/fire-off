package com.suzano.backend.productiveunit.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.locationtech.jts.geom.Point;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade JPA representando uma unidade produtiva.
 *
 * <p>Unidades produtivas sao areas florestais da Suzano onde
 * incidentes de fogo podem ocorrer.</p>
 */
@Entity
@Table(name = "productive_units")
public class ProductiveUnitEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, columnDefinition = "geography(Point,4326)")
    private Point location;

    @Column(name = "area_hectares", nullable = false)
    private Double areaHectares;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ProductiveUnitEntity() {
        this.createdAt = Instant.now();
    }

    public ProductiveUnitEntity(String name, String code, Point location, Double areaHectares) {
        this.name = name;
        this.code = code;
        this.location = location;
        this.areaHectares = areaHectares;
        this.createdAt = Instant.now();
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

    public Point getLocation() {
        return location;
    }

    public Double getAreaHectares() {
        return areaHectares;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setLocation(Point location) {
        this.location = location;
    }

    public void setAreaHectares(Double areaHectares) {
        this.areaHectares = areaHectares;
    }
}
