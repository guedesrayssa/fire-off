package com.suzano.core.domain.resource;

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
 * @since Sprint 2
 * @see DynamicResourceCluster
 * @see ResourceType
 * @see OperationalStatus
 */
public class Resource {

    private final String id;
    private String name;
    private ResourceType type;
    private OperationalStatus status;
    private GeoPoint location;
    private double speedKmh;
    private int mobilizationTimeMinutes;
    private int crewSize;
    private Instant lastStatusChange;
    private String notes;

    /**
     * Cria um novo recurso com ID e tipo especificados.
     *
     * @param id identificador único do recurso
     * @param type tipo do recurso
     */
    public Resource(String id, ResourceType type) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.type = Objects.requireNonNull(type, "Tipo não pode ser nulo");
        this.status = OperationalStatus.AVAILABLE;
        this.speedKmh = type.getAverageSpeedKmh();
        this.mobilizationTimeMinutes = type.getMobilizationTimeMinutes();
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
     * @param type tipo do recurso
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
     * Retorna a velocidade média do recurso em km/h.
     *
     * @return velocidade em km/h
     */
    public double getSpeedKmh() {
        return speedKmh;
    }

    /**
     * Define a velocidade média do recurso.
     *
     * @param speedKmh velocidade em km/h (deve ser positiva)
     */
    public void setSpeedKmh(double speedKmh) {
        if (speedKmh <= 0) {
            throw new IllegalArgumentException("Velocidade deve ser positiva");
        }
        this.speedKmh = speedKmh;
    }

    /**
     * Retorna o tempo de mobilização do recurso em minutos.
     *
     * @return tempo em minutos
     */
    public int getMobilizationTimeMinutes() {
        return mobilizationTimeMinutes;
    }

    /**
     * Define o tempo de mobilização do recurso.
     *
     * @param mobilizationTimeMinutes tempo em minutos (não negativo)
     */
    public void setMobilizationTimeMinutes(int mobilizationTimeMinutes) {
        if (mobilizationTimeMinutes < 0) {
            throw new IllegalArgumentException("Tempo de mobilização não pode ser negativo");
        }
        this.mobilizationTimeMinutes = mobilizationTimeMinutes;
    }

    /**
     * Retorna o tamanho da equipe.
     *
     * @return número de pessoas na equipe
     */
    public int getCrewSize() {
        return crewSize;
    }

    /**
     * Define o tamanho da equipe.
     *
     * @param crewSize número de pessoas (não negativo)
     */
    public void setCrewSize(int crewSize) {
        if (crewSize < 0) {
            throw new IllegalArgumentException("Tamanho da equipe não pode ser negativo");
        }
        this.crewSize = crewSize;
    }

    /**
     * Retorna o momento da última mudança de status.
     *
     * @return timestamp da última mudança
     */
    public Instant getLastStatusChange() {
        return lastStatusChange;
    }

    /**
     * Retorna as notas sobre o recurso.
     *
     * @return notas ou null
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Define as notas sobre o recurso.
     *
     * @param notes notas
     */
    public void setNotes(String notes) {
        this.notes = notes;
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
        double travelTimeMinutes = (distanceKm / speedKmh) * 60;
        return mobilizationTimeMinutes + travelTimeMinutes;
    }

    /**
     * Verifica se o recurso consegue chegar ao destino dentro do tempo limite.
     *
     * @param destination ponto de destino
     * @param maxMinutes tempo máximo em minutos
     * @return true se consegue chegar a tempo
     */
    public boolean canReachWithin(GeoPoint destination, double maxMinutes) {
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

    @Override
    public String toString() {
        return String.format("Resource[%s, %s, %s]",
                name != null ? name : id.substring(0, Math.min(8, id.length())),
                type,
                status);
    }
}
