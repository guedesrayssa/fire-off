package com.suzano.core.domain.fire;

import com.suzano.core.domain.organization.Farm;
import com.suzano.core.enums.IncidentLevel;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Ocorrência - Agrega múltiplos focos de incêndio em um único evento.
 * Representa um incidente de fogo que pode abranger múltiplas localizações dentro de uma fazenda.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public class Incident {

    private final String id;
    private String name;
    private IncidentStatus status;
    private IncidentLevel level;
    private GeoPoint centerLocation;
    private double riskFactor;
    private Instant startedAt;
    private Instant endedAt;
    private Farm farm;
    private final List<FireSpot> fireSpots;
    private final List<FireReport> reports;
    private final Map<ResourceType, Integer> resourceDemands;
    private String description;
    private String resolution;

    /**
     * Cria uma nova Ocorrência com o ID e nome especificados.
     *
     * @param id identificador único
     * @param name nome da ocorrência
     */
    public Incident(String id, String name) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
        this.status = IncidentStatus.OPEN;
        this.level = IncidentLevel.LOW;
        this.startedAt = Instant.now();
        this.fireSpots = new ArrayList<>();
        this.reports = new ArrayList<>();
        this.resourceDemands = new EnumMap<>(ResourceType.class);
    }

    /**
     * Cria uma nova Ocorrência com UUID gerado automaticamente.
     *
     * @param name nome da ocorrência
     */
    public Incident(String name) {
        this(UUID.randomUUID().toString(), name);
    }

    // Getters e Setters

    /**
     * Retorna o identificador único da ocorrência.
     *
     * @return ID da ocorrência
     */
    public String getId() {
        return id;
    }

    /**
     * Retorna o nome da ocorrência.
     *
     * @return nome
     */
    public String getName() {
        return name;
    }

    /**
     * Define o nome da ocorrência.
     *
     * @param name novo nome
     */
    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
    }

    /**
     * Retorna o status atual da ocorrência.
     *
     * @return status
     */
    public IncidentStatus getStatus() {
        return status;
    }

    /**
     * Retorna o nível de severidade da ocorrência.
     *
     * @return nível
     */
    public IncidentLevel getLevel() {
        return level;
    }

    /**
     * Define o nível de severidade da ocorrência.
     *
     * @param level nível
     */
    public void setLevel(IncidentLevel level) {
        this.level = Objects.requireNonNull(level, "Nível não pode ser nulo");
    }

    /**
     * Retorna a localização central da ocorrência.
     *
     * @return ponto geográfico central
     */
    public GeoPoint getCenterLocation() {
        return centerLocation;
    }

    /**
     * Define a localização central da ocorrência.
     *
     * @param centerLocation ponto geográfico central
     */
    public void setCenterLocation(GeoPoint centerLocation) {
        this.centerLocation = centerLocation;
    }

    /**
     * Retorna o fator de risco da ocorrência.
     *
     * @return fator de risco (0 a 5)
     */
    public double getRiskFactor() {
        return riskFactor;
    }

    /**
     * Define o fator de risco da ocorrência.
     *
     * @param riskFactor fator de risco (0 a 5)
     */
    public void setRiskFactor(double riskFactor) {
        if (riskFactor < 0 || riskFactor > 5) {
            throw new IllegalArgumentException("Fator de risco deve estar entre 0 e 5");
        }
        this.riskFactor = riskFactor;
        this.level = IncidentLevel.fromRiskFactor(riskFactor);
    }

    /**
     * Retorna o momento de início da ocorrência.
     *
     * @return timestamp de início
     */
    public Instant getStartedAt() {
        return startedAt;
    }

    /**
     * Retorna o momento de encerramento da ocorrência.
     *
     * @return timestamp de encerramento ou null
     */
    public Instant getEndedAt() {
        return endedAt;
    }

    /**
     * Retorna a fazenda onde a ocorrência está localizada.
     *
     * @return fazenda ou null
     */
    public Farm getFarm() {
        return farm;
    }

    /**
     * Define a fazenda onde a ocorrência está localizada.
     *
     * @param farm fazenda
     */
    public void setFarm(Farm farm) {
        this.farm = farm;
    }

    /**
     * Retorna a descrição da ocorrência.
     *
     * @return descrição ou null
     */
    public String getDescription() {
        return description;
    }

    /**
     * Define a descrição da ocorrência.
     *
     * @param description descrição
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Retorna a resolução da ocorrência.
     *
     * @return resolução ou null
     */
    public String getResolution() {
        return resolution;
    }

    /**
     * Define a resolução da ocorrência.
     *
     * @param resolution resolução
     */
    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    /**
     * Retorna uma visão imutável dos focos de incêndio.
     *
     * @return lista de focos
     */
    public List<FireSpot> getFireSpots() {
        return Collections.unmodifiableList(fireSpots);
    }

    /**
     * Retorna uma visão imutável dos reportes.
     *
     * @return lista de reportes
     */
    public List<FireReport> getReports() {
        return Collections.unmodifiableList(reports);
    }

    /**
     * Retorna uma visão imutável das demandas de recursos.
     *
     * @return mapa de demandas por tipo
     */
    public Map<ResourceType, Integer> getResourceDemands() {
        return Collections.unmodifiableMap(resourceDemands);
    }

    // Métodos de Ciclo de Vida

    /**
     * Inicia a operação de resposta, transicionando para IN_PROGRESS.
     *
     * @throws IllegalStateException se não estiver no status OPEN
     */
    public void startResponse() {
        if (status != IncidentStatus.OPEN) {
            throw new IllegalStateException("Só é possível iniciar resposta a partir do status OPEN, atual: " + status);
        }
        this.status = IncidentStatus.IN_PROGRESS;
    }

    /**
     * Resolve a ocorrência, transicionando para RESOLVED.
     *
     * @throws IllegalStateException se não estiver no status IN_PROGRESS
     */
    public void resolve() {
        if (status != IncidentStatus.IN_PROGRESS) {
            throw new IllegalStateException("Só é possível resolver a partir do status IN_PROGRESS, atual: " + status);
        }
        this.status = IncidentStatus.RESOLVED;
    }

    /**
     * Encerra a ocorrência, transicionando para CLOSED.
     *
     * @param resolution descrição de como a ocorrência foi resolvida
     * @throws IllegalStateException se não estiver no status RESOLVED
     */
    public void close(String resolution) {
        if (status != IncidentStatus.RESOLVED) {
            throw new IllegalStateException("Só é possível encerrar a partir do status RESOLVED, atual: " + status);
        }
        this.status = IncidentStatus.CLOSED;
        this.endedAt = Instant.now();
        this.resolution = resolution;
    }

    // Gerenciamento de Focos

    /**
     * Adiciona um foco de incêndio a esta ocorrência.
     *
     * @param fireSpot foco a adicionar
     * @throws IllegalStateException se a ocorrência não permitir adicionar focos
     */
    public void addFireSpot(FireSpot fireSpot) {
        Objects.requireNonNull(fireSpot, "Foco não pode ser nulo");
        if (!status.canAddFireSpots()) {
            throw new IllegalStateException("Não é possível adicionar focos no status: " + status);
        }
        if (!fireSpots.contains(fireSpot)) {
            fireSpots.add(fireSpot);
            fireSpot.setIncident(this);
            updateCenterLocation();
        }
    }

    /**
     * Remove um foco de incêndio desta ocorrência.
     *
     * @param fireSpot foco a remover
     * @return true se removido com sucesso
     */
    public boolean removeFireSpot(FireSpot fireSpot) {
        if (fireSpots.remove(fireSpot)) {
            fireSpot.setIncident(null);
            updateCenterLocation();
            return true;
        }
        return false;
    }

    /**
     * Adiciona um reporte de incêndio a esta ocorrência.
     *
     * @param report reporte a adicionar
     */
    public void addReport(FireReport report) {
        Objects.requireNonNull(report, "Reporte não pode ser nulo");
        if (!reports.contains(report)) {
            reports.add(report);
            report.setIncident(this);
        }
    }

    // Gerenciamento de Demanda de Recursos

    /**
     * Define a demanda para um tipo específico de recurso.
     *
     * @param type tipo de recurso
     * @param quantity quantidade necessária
     */
    public void setResourceDemand(ResourceType type, int quantity) {
        Objects.requireNonNull(type, "Tipo de recurso não pode ser nulo");
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantidade não pode ser negativa");
        }
        if (quantity == 0) {
            resourceDemands.remove(type);
        } else {
            resourceDemands.put(type, quantity);
        }
    }

    /**
     * Retorna a demanda para um tipo específico de recurso.
     *
     * @param type tipo de recurso
     * @return quantidade demandada
     */
    public int getResourceDemand(ResourceType type) {
        return resourceDemands.getOrDefault(type, 0);
    }

    /**
     * Retorna a demanda total de recursos de todos os tipos.
     *
     * @return demanda total
     */
    public int getTotalResourceDemand() {
        return resourceDemands.values().stream().mapToInt(Integer::intValue).sum();
    }

    // Métodos de Consulta

    /**
     * Verifica se todos os focos estão controlados ou extintos.
     *
     * @return true se todos controlados
     */
    public boolean allFireSpotsControlled() {
        return fireSpots.stream().allMatch(fs ->
                fs.getStatus() == com.suzano.core.enums.FireStatus.CONTROLLED ||
                fs.getStatus() == com.suzano.core.enums.FireStatus.EXTINGUISHED);
    }

    /**
     * Verifica se todos os focos estão extintos.
     *
     * @return true se todos extintos
     */
    public boolean allFireSpotsExtinguished() {
        return fireSpots.stream().allMatch(fs ->
                fs.getStatus() == com.suzano.core.enums.FireStatus.EXTINGUISHED);
    }

    /**
     * Verifica se esta ocorrência ainda está ativa.
     *
     * @return true se ativa
     */
    public boolean isActive() {
        return status.isActive();
    }

    /**
     * Retorna o número de focos ativos (não extintos).
     *
     * @return contagem de focos ativos
     */
    public int getActiveFireSpotCount() {
        return (int) fireSpots.stream().filter(FireSpot::isActive).count();
    }

    /**
     * Retorna a área total estimada de todos os focos.
     *
     * @return área total em hectares
     */
    public double getTotalEstimatedAreaHectares() {
        return fireSpots.stream()
                .mapToDouble(FireSpot::getEstimatedAreaHectares)
                .sum();
    }

    /**
     * Retorna a duração da ocorrência.
     *
     * @return duração
     */
    public Duration getDuration() {
        Instant end = endedAt != null ? endedAt : Instant.now();
        return Duration.between(startedAt, end);
    }

    /**
     * Calcula o nível máximo de incidente entre todos os focos.
     *
     * @return nível máximo
     */
    public IncidentLevel getMaxFireSpotLevel() {
        return fireSpots.stream()
                .map(FireSpot::getLevel)
                .max((l1, l2) -> Integer.compare(l1.getPriority(), l2.getPriority()))
                .orElse(IncidentLevel.LOW);
    }

    /**
     * Atualiza a localização central baseada em todos os focos.
     */
    private void updateCenterLocation() {
        if (fireSpots.isEmpty()) {
            return;
        }
        double avgLat = fireSpots.stream().mapToDouble(fs -> fs.getLocation().latitude()).average().orElse(0);
        double avgLon = fireSpots.stream().mapToDouble(fs -> fs.getLocation().longitude()).average().orElse(0);
        double avgAlt = fireSpots.stream().mapToDouble(fs -> fs.getLocation().altitude()).average().orElse(0);
        this.centerLocation = new GeoPoint(avgLat, avgLon, avgAlt);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Incident that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Incident[%s, %s, %s, focos=%d]", name, status, level, fireSpots.size());
    }
}
