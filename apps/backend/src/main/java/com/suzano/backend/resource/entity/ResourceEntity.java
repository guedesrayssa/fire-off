package com.suzano.backend.resource.entity;

import com.suzano.core.enums.OperationalStatus;
import com.suzano.core.enums.ResourceType;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.locationtech.jts.geom.Point;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade JPA que representa um recurso de combate a incêndio florestal.
 * <p>
 * Mapeia a tabela {@code resources} do banco de dados PostgreSQL.
 * Utiliza PostGIS para armazenamento de coordenadas geográficas.
 * <p>
 * Ciclo de vida do status operacional:
 * <ul>
 *   <li>AVAILABLE - Disponível para despacho</li>
 *   <li>DISPATCHED - Em trânsito para ocorrência</li>
 *   <li>ON_SITE - Em operação no local</li>
 *   <li>RETURNING - Retornando à base</li>
 *   <li>MAINTENANCE - Em manutenção</li>
 *   <li>OUT_OF_SERVICE - Fora de serviço</li>
 * </ul>
 *
 * @see OperationalStatus
 * @see ResourceType
 */
@Entity
@Table(name = "resources")
public class ResourceEntity {

    /**
     * Identificador único do recurso (UUID v4).
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Nome descritivo do recurso.
     * Exemplo: "Brigada A", "Caminhão-Pipa 01", "Helicóptero X1"
     */
    @Column(nullable = false)
    private String name;

    /**
     * Tipo de recurso de combate a incêndio.
     * Define características operacionais como velocidade média e tempo de mobilização.
     */
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(nullable = false, columnDefinition = "resource_type")
    private ResourceType type;

    /**
     * Status operacional atual do recurso.
     * Inicializado como AVAILABLE e evolui conforme o ciclo de operação.
     */
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(nullable = false, columnDefinition = "resource_status")
    private OperationalStatus status = OperationalStatus.AVAILABLE;

    /**
     * Localização geográfica atual do recurso.
     * Armazenado como GEOGRAPHY(POINT, 4326) no PostgreSQL com PostGIS.
     * Geralmente corresponde à posição da base de atuação.
     */
    @Column(nullable = false, columnDefinition = "geography(Point,4326)")
    private Point location;

    /**
     * Identificador da base de atuação à qual o recurso está associado.
     * Referência para BaseStationEntity.
     */
    @Column(name = "base_station_id", nullable = false)
    private UUID baseStationId;

    /**
     * Identificador do incidente ao qual o recurso está atualmente alocado.
     * Null se o recurso não está alocado a nenhum incidente.
     */
    @Column(name = "assigned_incident_id")
    private UUID assignedIncidentId;

    /**
     * Timestamp da última mudança de status operacional.
     * Atualizado sempre que o status do recurso muda.
     */
    @Column(name = "last_status_change", nullable = false)
    private Instant lastStatusChange;

    /**
     * Timestamp de criação do registro do recurso.
     * Definido automaticamente e não pode ser alterado.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Construtor protegido para uso do JPA.
     * Inicializa timestamps automaticamente.
     * Não utilizar diretamente.
     */
    protected ResourceEntity() {
        this.createdAt = Instant.now();
        this.lastStatusChange = Instant.now();
    }

    /**
     * Cria um novo recurso de combate a incêndio.
     *
     * @param name          nome descritivo do recurso
     * @param type          tipo de recurso (BRIGADE, TRUCK, VEHICLE_4X4, AIRCRAFT)
     * @param location      localização geográfica (PostGIS Point)
     * @param baseStationId UUID da base de atuação
     */
    public ResourceEntity(String name, ResourceType type, Point location, UUID baseStationId) {
        this.name = name;
        this.type = type;
        this.location = location;
        this.baseStationId = baseStationId;
        this.status = OperationalStatus.AVAILABLE;
        this.createdAt = Instant.now();
        this.lastStatusChange = Instant.now();
    }

    // ========== Getters ==========

    /**
     * @return UUID único do recurso
     */
    public UUID getId() {
        return id;
    }

    /**
     * @return nome descritivo do recurso
     */
    public String getName() {
        return name;
    }

    /**
     * @return tipo de recurso (BRIGADE, TRUCK, VEHICLE_4X4, AIRCRAFT)
     */
    public ResourceType getType() {
        return type;
    }

    /**
     * @return status operacional atual
     */
    public OperationalStatus getStatus() {
        return status;
    }

    /**
     * @return localização geográfica (PostGIS Point)
     */
    public Point getLocation() {
        return location;
    }

    /**
     * @return UUID da base de atuação
     */
    public UUID getBaseStationId() {
        return baseStationId;
    }

    /**
     * @return UUID do incidente ao qual está alocado, ou null se não alocado
     */
    public UUID getAssignedIncidentId() {
        return assignedIncidentId;
    }

    /**
     * @return timestamp da última mudança de status
     */
    public Instant getLastStatusChange() {
        return lastStatusChange;
    }

    /**
     * @return timestamp de criação do registro
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    // ========== Setters ==========

    /**
     * Atualiza o nome do recurso.
     *
     * @param name novo nome descritivo
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Atualiza o tipo de recurso.
     *
     * @param type novo tipo (BRIGADE, TRUCK, VEHICLE_4X4, AIRCRAFT)
     */
    public void setType(ResourceType type) {
        this.type = type;
    }

    /**
     * Atualiza o status operacional do recurso.
     * Registra automaticamente o timestamp da mudança.
     *
     * @param status novo status operacional
     */
    public void setStatus(OperationalStatus status) {
        this.status = status;
        this.lastStatusChange = Instant.now();
    }

    /**
     * Atualiza a localização geográfica do recurso.
     *
     * @param location nova localização (PostGIS Point)
     */
    public void setLocation(Point location) {
        this.location = location;
    }

    /**
     * Atualiza a base de atuação do recurso.
     *
     * @param baseStationId UUID da nova base
     */
    public void setBaseStationId(UUID baseStationId) {
        this.baseStationId = baseStationId;
    }

    /**
     * Aloca o recurso a um incidente.
     * Define o status para DISPATCHED e registra o timestamp.
     *
     * @param incidentId UUID do incidente
     */
    public void assignToIncident(UUID incidentId) {
        this.assignedIncidentId = incidentId;
        this.setStatus(OperationalStatus.DISPATCHED);
    }

    /**
     * Libera o recurso de uma alocação de incidente.
     * Define o status para AVAILABLE e limpa a referência.
     */
    public void unassignFromIncident() {
        this.assignedIncidentId = null;
        this.setStatus(OperationalStatus.AVAILABLE);
    }

    /**
     * Define manualmente a data/hora da última mudança de status.
     * Uso interno apenas.
     *
     * @param lastStatusChange novo timestamp
     */
    public void setLastStatusChange(Instant lastStatusChange) {
        this.lastStatusChange = lastStatusChange;
    }

    // ========== Métodos de Domínio ==========

    /**
     * Verifica se o recurso está disponível para alocação.
     *
     * @return true se o status for AVAILABLE
     */
    public boolean isAvailable() {
        return status == OperationalStatus.AVAILABLE;
    }

    /**
     * Verifica se o recurso está em operação (despachado, no local ou retornando).
     *
     * @return true se está operando
     */
    public boolean isOperating() {
        return status.isOperating();
    }

    /**
     * Verifica se o recurso está indisponível (manutenção ou fora de serviço).
     *
     * @return true se está indisponível
     */
    public boolean isUnavailable() {
        return status.isUnavailable();
    }

    /**
     * Verifica se o recurso está alocado a um incidente.
     *
     * @return true se assignedIncidentId não é null
     */
    public boolean isAssigned() {
        return assignedIncidentId != null;
    }

    @Override
    public String toString() {
        return String.format("ResourceEntity[id=%s, name=%s, type=%s, status=%s, assigned=%s]",
                id, name, type, status, assignedIncidentId != null ? assignedIncidentId : "none");
    }
}
