package com.suzano.core.domain.fire;

import com.suzano.core.domain.organization.ProductiveUnit;
import com.suzano.core.domain.resource.Resource;
import com.suzano.core.enums.FireStatus;
import com.suzano.core.enums.FireType;
import com.suzano.core.enums.IncidentLevel;
import com.suzano.core.geo.GeoPoint;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Foco de Incêndio - Ponto individual de detecção de fogo.
 * Representa um único ponto de detecção de incêndio com seu ciclo de vida e recursos alocados.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public class FireSpot {

    private final String id;
    private GeoPoint location;
    private FireStatus status;
    private FireType fireType;
    private IncidentLevel level;
    private double estimatedAreaHectares;
    private double intensityKwPerMeter;
    private Instant detectedAt;
    private Instant confirmedAt;
    private Instant responseStartedAt;
    private Instant controlledAt;
    private Instant extinguishedAt;
    private ProductiveUnit productiveUnit;
    private Incident incident;
    private final List<Resource> assignedResources;
    private String notes;

    /**
     * Cria um novo FireSpot com o ID e localização especificados.
     *
     * @param id identificador único
     * @param location localização geográfica do foco
     */
    public FireSpot(String id, GeoPoint location) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.location = Objects.requireNonNull(location, "Localização não pode ser nula");
        this.status = FireStatus.DETECTED;
        this.level = IncidentLevel.LOW;
        this.fireType = FireType.SURFACE;
        this.detectedAt = Instant.now();
        this.assignedResources = new ArrayList<>();
    }

    /**
     * Cria um novo FireSpot com UUID gerado automaticamente.
     *
     * @param location localização geográfica do foco
     */
    public FireSpot(GeoPoint location) {
        this(UUID.randomUUID().toString(), location);
    }

    // Getters e Setters

    /**
     * Retorna o identificador único do foco.
     *
     * @return ID do foco
     */
    public String getId() {
        return id;
    }

    /**
     * Retorna a localização geográfica do foco.
     *
     * @return ponto geográfico
     */
    public GeoPoint getLocation() {
        return location;
    }

    /**
     * Define a localização geográfica do foco.
     *
     * @param location ponto geográfico
     */
    public void setLocation(GeoPoint location) {
        this.location = Objects.requireNonNull(location, "Localização não pode ser nula");
    }

    /**
     * Retorna o status atual do foco.
     *
     * @return status do ciclo de vida
     */
    public FireStatus getStatus() {
        return status;
    }

    /**
     * Retorna o tipo de incêndio.
     *
     * @return tipo de fogo
     */
    public FireType getFireType() {
        return fireType;
    }

    /**
     * Define o tipo de incêndio.
     *
     * @param fireType tipo de fogo
     */
    public void setFireType(FireType fireType) {
        this.fireType = fireType;
    }

    /**
     * Retorna o nível de severidade do foco.
     *
     * @return nível de incidente
     */
    public IncidentLevel getLevel() {
        return level;
    }

    /**
     * Retorna a área estimada em hectares.
     *
     * @return área em hectares
     */
    public double getEstimatedAreaHectares() {
        return estimatedAreaHectares;
    }

    /**
     * Define a área estimada em hectares.
     *
     * @param estimatedAreaHectares área em hectares (não negativa)
     */
    public void setEstimatedAreaHectares(double estimatedAreaHectares) {
        if (estimatedAreaHectares < 0) {
            throw new IllegalArgumentException("Área estimada não pode ser negativa");
        }
        this.estimatedAreaHectares = estimatedAreaHectares;
    }

    /**
     * Retorna a intensidade do fogo em kW/m.
     *
     * @return intensidade em kW por metro
     */
    public double getIntensityKwPerMeter() {
        return intensityKwPerMeter;
    }

    /**
     * Define a intensidade do fogo em kW/m.
     *
     * @param intensityKwPerMeter intensidade (não negativa)
     */
    public void setIntensityKwPerMeter(double intensityKwPerMeter) {
        if (intensityKwPerMeter < 0) {
            throw new IllegalArgumentException("Intensidade não pode ser negativa");
        }
        this.intensityKwPerMeter = intensityKwPerMeter;
    }

    /**
     * Retorna o momento da detecção.
     *
     * @return timestamp da detecção
     */
    public Instant getDetectedAt() {
        return detectedAt;
    }

    /**
     * Retorna o momento da confirmação.
     *
     * @return timestamp da confirmação ou null
     */
    public Instant getConfirmedAt() {
        return confirmedAt;
    }

    /**
     * Retorna o momento do início da resposta.
     *
     * @return timestamp do início da resposta ou null
     */
    public Instant getResponseStartedAt() {
        return responseStartedAt;
    }

    /**
     * Retorna o momento em que foi controlado.
     *
     * @return timestamp do controle ou null
     */
    public Instant getControlledAt() {
        return controlledAt;
    }

    /**
     * Retorna o momento da extinção.
     *
     * @return timestamp da extinção ou null
     */
    public Instant getExtinguishedAt() {
        return extinguishedAt;
    }

    /**
     * Retorna a unidade produtiva onde o foco foi detectado.
     *
     * @return unidade produtiva ou null
     */
    public ProductiveUnit getProductiveUnit() {
        return productiveUnit;
    }

    /**
     * Define a unidade produtiva onde o foco foi detectado.
     *
     * @param productiveUnit unidade produtiva
     */
    public void setProductiveUnit(ProductiveUnit productiveUnit) {
        this.productiveUnit = productiveUnit;
    }

    /**
     * Retorna a ocorrência associada a este foco.
     *
     * @return ocorrência ou null
     */
    public Incident getIncident() {
        return incident;
    }

    /**
     * Define a ocorrência associada. Método interno usado por Incident.
     *
     * @param incident ocorrência
     */
    void setIncident(Incident incident) {
        this.incident = incident;
    }

    /**
     * Retorna uma visão imutável dos recursos atribuídos.
     *
     * @return lista de recursos
     */
    public List<Resource> getAssignedResources() {
        return Collections.unmodifiableList(assignedResources);
    }

    /**
     * Retorna as notas sobre o foco.
     *
     * @return notas ou null
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Define as notas sobre o foco.
     *
     * @param notes notas
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    // Métodos de Ciclo de Vida

    /**
     * Confirma a detecção do foco, transicionando de DETECTED para CONFIRMED.
     *
     * @throws IllegalStateException se não estiver no status DETECTED
     */
    public void confirm() {
        if (status != FireStatus.DETECTED) {
            throw new IllegalStateException("Só é possível confirmar a partir do status DETECTED, atual: " + status);
        }
        this.status = FireStatus.CONFIRMED;
        this.confirmedAt = Instant.now();
    }

    /**
     * Inicia a resposta de combate, transicionando para IN_RESPONSE.
     *
     * @throws IllegalStateException se não estiver no status CONFIRMED
     */
    public void startResponse() {
        if (status != FireStatus.CONFIRMED) {
            throw new IllegalStateException("Só é possível iniciar resposta a partir do status CONFIRMED, atual: " + status);
        }
        this.status = FireStatus.IN_RESPONSE;
        this.responseStartedAt = Instant.now();
    }

    /**
     * Marca o foco como controlado, transicionando para CONTROLLED.
     *
     * @throws IllegalStateException se não estiver no status IN_RESPONSE
     */
    public void markControlled() {
        if (status != FireStatus.IN_RESPONSE) {
            throw new IllegalStateException("Só é possível marcar como controlado a partir do status IN_RESPONSE, atual: " + status);
        }
        this.status = FireStatus.CONTROLLED;
        this.controlledAt = Instant.now();
    }

    /**
     * Marca o foco como completamente extinto, transicionando para EXTINGUISHED.
     *
     * @throws IllegalStateException se não estiver no status CONTROLLED
     */
    public void extinguish() {
        if (status != FireStatus.CONTROLLED) {
            throw new IllegalStateException("Só é possível extinguir a partir do status CONTROLLED, atual: " + status);
        }
        this.status = FireStatus.EXTINGUISHED;
        this.extinguishedAt = Instant.now();
    }

    /**
     * Escala o nível do incidente para o próximo nível mais alto.
     *
     * @return o novo nível do incidente
     */
    public IncidentLevel escalateLevel() {
        this.level = level.escalate();
        return level;
    }

    /**
     * Define o nível do incidente diretamente.
     *
     * @param level nível do incidente
     */
    public void setLevel(IncidentLevel level) {
        this.level = Objects.requireNonNull(level, "Nível não pode ser nulo");
    }

    // Gerenciamento de Recursos

    /**
     * Atribui um recurso a este foco de incêndio.
     *
     * @param resource recurso a atribuir
     */
    public void assignResource(Resource resource) {
        Objects.requireNonNull(resource, "Recurso não pode ser nulo");
        if (!assignedResources.contains(resource)) {
            assignedResources.add(resource);
        }
    }

    /**
     * Remove um recurso deste foco de incêndio.
     *
     * @param resource recurso a remover
     * @return true se removido com sucesso
     */
    public boolean removeResource(Resource resource) {
        return assignedResources.remove(resource);
    }

    /**
     * Remove todos os recursos atribuídos.
     */
    public void clearResources() {
        assignedResources.clear();
    }

    // Métodos de Consulta

    /**
     * Verifica se este foco ainda está ativo (não extinto).
     *
     * @return true se ativo
     */
    public boolean isActive() {
        return status.isActive();
    }

    /**
     * Verifica se este foco requer alocação de recursos.
     *
     * @return true se recursos são necessários
     */
    public boolean requiresResources() {
        return status.requiresResources();
    }

    /**
     * Verifica se este foco tem o mínimo de recursos recomendados para seu nível.
     *
     * @return true se tem recursos mínimos
     */
    public boolean hasMinimumResources() {
        return assignedResources.size() >= level.getMinimumResources();
    }

    /**
     * Retorna a duração desde a detecção.
     *
     * @return duração ativa
     */
    public Duration getActiveDuration() {
        Instant end = extinguishedAt != null ? extinguishedAt : Instant.now();
        return Duration.between(detectedAt, end);
    }

    /**
     * Retorna o tempo de resposta (tempo desde detecção até início da resposta).
     * Retorna null se a resposta ainda não começou.
     *
     * @return tempo de resposta ou null
     */
    public Duration getResponseTime() {
        if (responseStartedAt == null) {
            return null;
        }
        return Duration.between(detectedAt, responseStartedAt);
    }

    /**
     * Calcula a distância até outro foco de incêndio.
     *
     * @param other outro foco
     * @return distância em km
     */
    public double distanceTo(FireSpot other) {
        return location.distanceTo(other.location);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FireSpot that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("FireSpot[%s, %s, %s, recursos=%d]",
                id.substring(0, 8), status, level, assignedResources.size());
    }
}
