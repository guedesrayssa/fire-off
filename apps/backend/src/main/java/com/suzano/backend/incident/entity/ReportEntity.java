package com.suzano.backend.incident.entity;

import com.suzano.core.enums.ReportSource;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.locationtech.jts.geom.Point;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Entidade JPA que representa um reporte de incendio.
 * <p>
 * Um incidente pode ter multiplos reportes de diferentes fontes.
 * Mapeia a tabela {@code reports} do banco de dados PostgreSQL.
 *
 * @see ReportSource
 * @see IncidentEntity
 */
@Entity
@Table(name = "reports")
public class ReportEntity {

    /**
     * Identificador unico do reporte (UUID v4).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Incidente ao qual este reporte pertence.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id")
    private IncidentEntity incident;

    /**
     * Lista de fontes que reportaram este incidente.
     * Armazenado como varchar[] no PostgreSQL, convertido para enum no codigo.
     */
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "sources", nullable = false, columnDefinition = "varchar[]")
    private String[] sources;

    /**
     * Localizacao geografica do reporte.
     * Pode diferir levemente da localizacao do incidente.
     */
    @Column(nullable = false, columnDefinition = "geography(Point,4326)")
    private Point location;

    /**
     * Timestamp de criacao do reporte.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Construtor protegido para uso do JPA.
     */
    protected ReportEntity() {
        this.createdAt = Instant.now();
    }

    /**
     * Cria um novo reporte.
     *
     * @param incident incidente associado
     * @param sources  fontes do reporte (como enums)
     * @param location localizacao do reporte
     */
    public ReportEntity(IncidentEntity incident, List<ReportSource> sources, Point location) {
        this.incident = incident;
        this.sources = sources.stream()
                .map(ReportSource::name)
                .toArray(String[]::new);
        this.location = location;
        this.createdAt = Instant.now();
    }

    // ========== Getters ==========

    public UUID getId() {
        return id;
    }

    public IncidentEntity getIncident() {
        return incident;
    }

    /**
     * Retorna as fontes como lista de enums.
     *
     * @return lista de ReportSource
     */
    public List<ReportSource> getSources() {
        if (sources == null) {
            return List.of();
        }
        return Arrays.stream(sources)
                .map(ReportSource::valueOf)
                .toList();
    }

    public Point getLocation() {
        return location;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    // ========== Setters ==========

    public void setIncident(IncidentEntity incident) {
        this.incident = incident;
    }

    /**
     * Define as fontes a partir de lista de enums.
     *
     * @param sources lista de ReportSource
     */
    public void setSources(List<ReportSource> sources) {
        this.sources = sources.stream()
                .map(ReportSource::name)
                .toArray(String[]::new);
    }

    public void setLocation(Point location) {
        this.location = location;
    }
}
