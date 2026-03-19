package com.suzano.backend.incident.entity;

import com.suzano.core.enums.IncidentStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.locationtech.jts.geom.Point;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade JPA que representa um incidente de incendio florestal.
 * <p>
 * Mapeia a tabela {@code incidents} do banco de dados PostgreSQL.
 * Utiliza PostGIS para armazenamento de coordenadas geograficas.
 * <p>
 * Ciclo de vida do status:
 * <ul>
 *   <li>OPEN - Incidente registrado, aguardando recursos</li>
 *   <li>WAITING_OPERATOR - Recursos sugeridos pelo algoritmo, aguardando decisao</li>
 *   <li>IN_PROGRESS - Recursos no local, combate em andamento</li>
 *   <li>SOLVED - Incidente resolvido</li>
 * </ul>
 *
 * @see IncidentStatus
 */
@Entity
@Table(name = "incidents")
public class IncidentEntity {

    /**
     * Identificador unico do incidente (UUID v4).
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Localizacao geografica do incidente.
     * Armazenado como GEOGRAPHY(POINT, 4326) no PostgreSQL com PostGIS.
     */
    @Column(nullable = false, columnDefinition = "geography(Point,4326)")
    private Point location;

    /**
     * Fator de risco calculado para o incidente.
     * Valor entre 0.0 (baixo risco) e 5.0 (alto risco).
     * Utilizado pelo algoritmo de alocacao para priorizar recursos.
     */
    @Column(name = "risk_factor", nullable = false)
    private Double riskFactor;

    /**
     * Nivel de severidade do incidente (1 a 5).
     * Determina a quantidade de recursos necessarios via tabela demand_by_level.
     */
    @Column(nullable = false)
    private Integer level;

    /**
     * Status atual do incidente no ciclo de vida.
     */
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(nullable = false, columnDefinition = "incident_status")
    private IncidentStatus status = IncidentStatus.OPEN;

    /**
     * Indica se o incidente foi confirmado em campo.
     * Incidentes de satelite comecam como nao confirmados.
     */
    @Column(nullable = false)
    private Boolean confirmed = false;

    /**
     * Referencia opcional a unidade produtiva onde o incidente ocorreu.
     */
    @Column(name = "productive_unit_id")
    private UUID productiveUnitId;

    /**
     * Usuario que criou o registro do incidente.
     */
    @Column(name = "created_by")
    private UUID createdBy;

    /**
     * Timestamp de criacao do registro.
     * Definido automaticamente e nao pode ser alterado.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Timestamp de quando o incidente foi resolvido.
     * Null enquanto o incidente estiver ativo.
     */
    @Column(name = "solved_at")
    private Instant solvedAt;

    /**
     * Construtor protegido para uso do JPA.
     * Nao utilizar diretamente.
     */
    protected IncidentEntity() {
        this.createdAt = Instant.now();
    }

    /**
     * Cria um novo incidente com localizacao e confirmacao.
     * <p>
     * O riskFactor e level sao inicializados com valores default (0.0 e 1)
     * e devem ser calculados posteriormente pelo modulo risk.
     *
     * @param location  localizacao geografica (PostGIS Point)
     * @param confirmed se o incidente foi confirmado em campo
     * @param createdBy UUID do usuario que esta criando
     */
    public IncidentEntity(Point location, Boolean confirmed, UUID createdBy) {
        this.location = location;
        this.confirmed = confirmed;
        this.createdBy = createdBy;
        this.riskFactor = 0.0;
        this.level = 1;
        this.createdAt = Instant.now();
    }

    /**
     * Cria um novo incidente com todos os dados.
     *
     * @param location   localizacao geografica (PostGIS Point)
     * @param riskFactor fator de risco (0.0 a 5.0)
     * @param level      nivel de severidade (1 a 5)
     * @param confirmed  se o incidente foi confirmado em campo
     * @param createdBy  UUID do usuario que esta criando
     * @throws IllegalArgumentException se riskFactor ou level estiverem fora dos limites
     */
    public IncidentEntity(Point location, Double riskFactor, Integer level, Boolean confirmed, UUID createdBy) {
        if (riskFactor < 0 || riskFactor > 5) {
            throw new IllegalArgumentException("Fator de risco deve estar entre 0 e 5");
        }
        if (level < 1 || level > 5) {
            throw new IllegalArgumentException("Nivel deve estar entre 1 e 5");
        }

        this.location = location;
        this.riskFactor = riskFactor;
        this.level = level;
        this.confirmed = confirmed;
        this.createdBy = createdBy;
        this.createdAt = Instant.now();
    }

    // ========== Getters ==========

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

    public UUID getProductiveUnitId() {
        return productiveUnitId;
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

    // ========== Setters ==========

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

    public void setProductiveUnitId(UUID productiveUnitId) {
        this.productiveUnitId = productiveUnitId;
    }

    public void setSolvedAt(Instant solvedAt) {
        this.solvedAt = solvedAt;
    }

    // ========== Metodos de dominio ==========

    /**
     * Verifica se o incidente ainda esta ativo (nao resolvido).
     *
     * @return true se status for OPEN, WAITING_OPERATOR ou IN_PROGRESS
     */
    public boolean isActive() {
        return status == IncidentStatus.OPEN ||
               status == IncidentStatus.WAITING_OPERATOR ||
               status == IncidentStatus.IN_PROGRESS;
    }

    /**
     * Marca o incidente como resolvido.
     * Define o status para SOLVED e registra o timestamp.
     *
     * @throws IllegalStateException se o incidente ja estiver resolvido
     */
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
