package com.suzano.core.domain.resource;

import com.suzano.core.domain.fire.Incident;
import com.suzano.core.enums.OperationalStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Recurso individual de combate a incêndio.
 * <p>
 * Representa um recurso físico como uma brigada, caminhão-pipa, veículo 4x4 ou
 * aeronave. Cada recurso tem a sua própria localização geográfica e características
 * operacionais (velocidade, tempo de mobilização, etc.).
 * <p>
 * Antes de executar o algoritmo de alocação, recursos próximos do mesmo tipo
 * são agrupados em {@link DynamicResourceCluster} para reduzir o tamanho do
 * grafo de fluxo. A localização do recurso é usada nesse processo de clustering.
 * <p>
 * O ciclo de vida operacional segue: AVAILABLE → DISPATCHED → ON_SITE → RETURNING → AVAILABLE
 *
 * @author Grupo 04
 * @version 0.2
 * @see DynamicResourceCluster
 * @see ResourceType
 * @see OperationalStatus
 * @since Sprint 2
 */
public class Resource {

    private final String id;
    private String name;
    private ResourceType type;
    private OperationalStatus status;
    private Incident assignedIncident;
    private GeoPoint location;
    private Instant lastStatusChange;

    /**
     * Cria um novo recurso com ID e tipo especificados.
     *
     * @param id   identificador único do recurso
     * @param type tipo do recurso
     */
    public Resource(String id, ResourceType type) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.type = Objects.requireNonNull(type, "Tipo não pode ser nulo");
        this.status = OperationalStatus.AVAILABLE;
        this.lastStatusChange = Instant.now();
    }

    /**
     * Cria um novo recurso com UUID gerado automaticamente.
     *
     * @param type tipo do recurso
     */
    public Resource(ResourceType type) {
        this(UUID.randomUUID().toString(), type);
    }

    /**
     * Cria um recurso com tipo e localização.
     *
     * @param type     tipo do recurso
     * @param location localização geográfica
     */
    public Resource(ResourceType type, GeoPoint location) {
        this(type);
        this.location = location;
    }

    // Getters e Setters

    /**
     * Retorna o identificador único do recurso.
     *
     * @return ID do recurso
     */
    public String getId() {
        return id;
    }

    /**
     * Retorna o nome do recurso.
     *
     * @return nome do recurso ou null
     */
    public String getName() {
        return name;
    }

    /**
     * Define o nome do recurso.
     *
     * @param name nome do recurso
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Retorna o tipo do recurso.
     *
     * @return tipo do recurso (BRIGADE, TRUCK, etc.)
     */
    public ResourceType getType() {
        return type;
    }

    /**
     * Define o status operacional do recurso.
     *
     * @param status novo status operacional
     */
    public void setStatus(OperationalStatus status) {
        this.status = status;
    }

    /**
     * Retorna a ocorrência atualmente atribuída ao recurso, ou null se não estiver
     *
     * @return ocorrência atribuída ou null
     */
    public Incident getAssignedIncident() {
        return assignedIncident;
    }

    /**
     * Define a ocorrência atribuída ao recurso. Pode ser null para indicar que o recurso
     *
     * @param assignedIncident ocorrência atribuída ou null para desatribuir
     */
    public void setAssignedIncident(Incident assignedIncident) {
        this.assignedIncident = assignedIncident;
    }

    /**
     * Define o momento da última mudança de status. Normalmente atualizado automaticamente
     *
     * @param lastStatusChange timestamp da última mudança de status
     */
    public void setLastStatusChange(Instant lastStatusChange) {
        this.lastStatusChange = lastStatusChange;
    }

    /**
     * Define o tipo do recurso.
     *
     * @param type tipo do recurso
     */
    public void setType(ResourceType type) {
        this.type = Objects.requireNonNull(type, "Tipo não pode ser nulo");
    }

    /**
     * Retorna o status operacional atual.
     *
     * @return status do recurso
     */
    public OperationalStatus getStatus() {
        return status;
    }

    /**
     * Retorna a localização atual do recurso.
     *
     * @return ponto geográfico ou null se não definida
     */
    public GeoPoint getLocation() {
        return location;
    }

    /**
     * Define a localização do recurso.
     *
     * @param location ponto geográfico
     */
    public void setLocation(GeoPoint location) {
        this.location = location;
    }

    /**
     * Retorna o momento da última mudança de status.
     *
     * @return timestamp da última mudança
     */
    public Instant getLastStatusChange() {
        return lastStatusChange;
    }

    // Métodos de operação

    /**
     * Despacha o recurso para uma ocorrência.
     *
     * @throws IllegalStateException se o recurso não estiver disponível
     */
    public void dispatch() {
        if (status != OperationalStatus.AVAILABLE) {
            throw new IllegalStateException("Recurso não disponível para despacho. Status atual: " + status);
        }
        updateStatus(OperationalStatus.DISPATCHED);
    }

    /**
     * Marca o recurso como chegou no local.
     *
     * @throws IllegalStateException se o recurso não estiver em trânsito
     */
    public void arriveOnSite() {
        if (status != OperationalStatus.DISPATCHED) {
            throw new IllegalStateException("Recurso não está em trânsito. Status atual: " + status);
        }
        updateStatus(OperationalStatus.ON_SITE);
    }

    /**
     * Inicia o retorno do recurso.
     *
     * @throws IllegalStateException se o recurso não estiver no local
     */
    public void startReturn() {
        if (status != OperationalStatus.ON_SITE) {
            throw new IllegalStateException("Recurso não está no local. Status atual: " + status);
        }
        updateStatus(OperationalStatus.RETURNING);
    }

    /**
     * Marca o recurso como retornado e disponível.
     *
     * @throws IllegalStateException se o recurso não estiver retornando
     */
    public void returnToBase() {
        if (status != OperationalStatus.RETURNING) {
            throw new IllegalStateException("Recurso não está retornando. Status atual: " + status);
        }
        updateStatus(OperationalStatus.AVAILABLE);
    }

    /**
     * Coloca o recurso em manutenção.
     */
    public void setMaintenance() {
        updateStatus(OperationalStatus.MAINTENANCE);
    }

    /**
     * Coloca o recurso fora de serviço.
     */
    public void setOutOfService() {
        updateStatus(OperationalStatus.OUT_OF_SERVICE);
    }

    /**
     * Marca o recurso como disponível.
     */
    public void setAvailable() {
        updateStatus(OperationalStatus.AVAILABLE);
    }

    // Métodos de consulta

    /**
     * Verifica se o recurso está disponível para despacho.
     *
     * @return true se disponível
     */
    public boolean isAvailable() {
        return status == OperationalStatus.AVAILABLE;
    }

    /**
     * Verifica se o recurso está em operação (despachado, no local ou retornando).
     *
     * @return true se em operação
     */
    public boolean isOperating() {
        return status.isOperating();
    }

    /**
     * Verifica se o recurso está indisponível (manutenção ou fora de serviço).
     *
     * @return true se indisponível
     */
    public boolean isUnavailable() {
        return status.isUnavailable();
    }

    /**
     * Retorna a velocidade média de deslocamento do recurso em km/h.
     *
     * @return velocidade média em km/h
     */
    public double getAverageSpeedKmh() {
        return type.getAverageSpeedKmh();
    }

    /**
     * Retorna o tempo de mobilização do recurso em minutos.
     *
     * @return tempo de mobilização em minutos
     */
    public double getMobilizationTimeMinutes() {
        return type.getMobilizationTimeMinutes();
    }

    /**
     * Estima o tempo de resposta até um destino em minutos.
     * Inclui tempo de mobilização mais tempo de deslocamento.
     *
     * @param destination ponto de destino
     * @return tempo estimado em minutos
     * @throws IllegalStateException se a localização não estiver definida
     */
    public double estimateResponseTimeMinutes(GeoPoint destination) {
        if (location == null) {
            throw new IllegalStateException("Localização do recurso não definida");
        }

        double distanceKm = location.distanceTo(destination);
        return type.estimateTravelTimeMinutes(distanceKm);
    }

    /**
     * Verifica se o recurso consegue chegar ao destino dentro do tempo limite.
     *
     * @param destination ponto de destino
     * @param maxMinutes  tempo máximo em minutos
     * @return true se consegue chegar a tempo
     */
    public boolean canReachWithin(GeoPoint destination, int maxMinutes) {
        return estimateResponseTimeMinutes(destination) <= maxMinutes;
    }

    /**
     * Calcula a distância até um ponto de destino.
     *
     * @param destination ponto de destino
     * @return distância em km
     * @throws IllegalStateException se a localização não estiver definida
     */
    public double distanceTo(GeoPoint destination) {
        if (location == null) {
            throw new IllegalStateException("Localização do recurso não definida");
        }
        return location.distanceTo(destination);
    }

    private void updateStatus(OperationalStatus newStatus) {
        this.status = newStatus;
        this.lastStatusChange = Instant.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Resource that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}
