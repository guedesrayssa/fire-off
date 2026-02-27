package com.suzano.core.domain.fire;

import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.resource.Resource;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

/**
 * Ocorrência - Agrega múltiplos focos de incêndio em um único evento.
 * Representa um incidente de fogo que pode abranger múltiplas localizações dentro de uma fazenda.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public class Incident {

    // Por enquanto, o ID é aleatório, futuramente trocaremos pela geração do banco de dados feito por AUTO_INCREMENT
    private final int id;

    private final Farm farm;
    private GeoPoint centerLocation;

    private IncidentStatus currentStatus;
    private int level;
    private double riskFactor;
    private double estimatedAreaHectares;

    private final Instant createdAt;
    private Instant solvedAt;

    private final List<FireReport> reports = new ArrayList<>();
    private final Map<ResourceType, Integer> resourceDemands = new EnumMap<>(ResourceType.class);
    private final List<Resource> allocatedResources = new ArrayList<>();
    private final EnumMap<IncidentStatus, Long> statusHistory = new EnumMap<>(IncidentStatus.class);

    /**
     * Cria uma nova ocorrência de incêndio.
     *
     * @param id            identificador único da ocorrência
     * @param farm          fazenda onde ocorreu o incêndio
     * @param location      localização central do incêndio
     * @param initialStatus status inicial da ocorrência
     * @param level         nível de gravidade (1-5)
     * @param riskFactor    fator de risco calculado
     */
    public Incident(int id, Farm farm, GeoPoint location, IncidentStatus initialStatus, int level, double riskFactor) {
        this.id = id;
        this.farm = Objects.requireNonNull(farm, "Fazenda não pode ser nula");
        this.centerLocation = Objects.requireNonNull(location, "Localização não pode ser nula");
        this.currentStatus = Objects.requireNonNull(initialStatus, "Status inicial não pode ser nulo");
        this.level = level;
        this.riskFactor = riskFactor;
        this.createdAt = Instant.now();
        changeStatus(initialStatus);
    }

    /**
     * Retorna o identificador único da ocorrência.
     *
     * @return identificador único da ocorrência
     */
    public int getId() {
        return id;
    }

    /**
     * Retorna a fazenda associada a esta ocorrência.
     *
     * @return fazenda
     */
    public Farm getFarm() {
        return farm;
    }

    /**
     * Retorna a localização central da ocorrência.
     * O centro é recalculado automaticamente quando novos reportes são adicionados.
     *
     * @return ponto geográfico do centro da ocorrência
     */
    public GeoPoint getCenterLocation() {
        return centerLocation;
    }

    /**
     * Retorna o status atual da ocorrência.
     *
     * @return status atual
     * @see IncidentStatus
     */
    public IncidentStatus getCurrentStatus() {
        return currentStatus;
    }

    /**
     * Define o status atual da ocorrência diretamente, sem registrar no histórico.
     * Para transições com registro no histórico, use {@link #changeStatus(IncidentStatus)}.
     *
     * @param currentStatus novo status
     */
    public void setCurrentStatus(IncidentStatus currentStatus) {
        this.currentStatus = currentStatus;
    }

    /**
     * Retorna o nível de gravidade da ocorrência.
     *
     * @return nível de gravidade (1-5, onde 5 é mais grave)
     */
    public int getLevel() {
        return level;
    }

    /**
     * Define o nível de gravidade da ocorrência.
     *
     * @param level nível de gravidade (1-5)
     */
    public void setLevel(int level) {
        this.level = level;
    }

    /**
     * Retorna o fator de risco calculado para esta ocorrência.
     *
     * @return fator de risco
     */
    public double getRiskFactor() {
        return riskFactor;
    }

    /**
     * Define o fator de risco da ocorrência.
     *
     * @param riskFactor fator de risco calculado
     */
    public void setRiskFactor(double riskFactor) {
        this.riskFactor = riskFactor;
    }

    /**
     * Retorna o instante em que a ocorrência foi criada.
     *
     * @return timestamp de criação
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * Retorna o instante em que a ocorrência foi resolvida.
     *
     * @return timestamp de resolução, ou null se ainda não foi resolvida
     */
    public Instant getSolvedAt() {
        return solvedAt;
    }

    /**
     * Define o instante em que a ocorrência foi resolvida.
     *
     * @param solvedAt timestamp de resolução
     */
    public void setSolvedAt(Instant solvedAt) {
        this.solvedAt = solvedAt;
    }

    /**
     * Retorna a lista de reportes associados a esta ocorrência.
     *
     * @return lista de reportes de incêndio
     */
    public List<FireReport> getReports() {
        return reports;
    }

    /**
     * Retorna o mapa de demandas de recursos por tipo.
     *
     * @return mapa de tipo de recurso para quantidade demandada
     */
    public Map<ResourceType, Integer> getResourceDemands() {
        return resourceDemands;
    }

    /**
     * Retorna a lista de recursos alocados para esta ocorrência.
     *
     * @return lista de recursos alocados
     */
    public List<Resource> getAllocatedResources() {
        return allocatedResources;
    }

    /**
     * Retorna o histórico de transições de status com timestamps.
     *
     * @return mapa de status para timestamp (em milissegundos desde epoch)
     */
    public EnumMap<IncidentStatus, Long> getStatusHistory() {
        return statusHistory;
    }

    /**
     * Retorna a área estimada afetada pelo incêndio em hectares.
     *
     * @return área estimada em hectares
     */
    public double getEstimatedAreaHectares() {
        return estimatedAreaHectares;
    }

    // Métodos de Ciclo de Vida

    /**
     * Inicia a operação de resposta, transicionando para IN_PROGRESS.
     *
     * @throws IllegalStateException se não estiver no status OPEN
     */
    public void startResponse() {
        if (currentStatus != IncidentStatus.OPEN) {
            throw new IllegalStateException("Só é possível iniciar resposta a partir do status OPEN, atual: " + currentStatus);
        }

        changeStatus(IncidentStatus.IN_PROGRESS);
    }

    /**
     * Encerra a ocorrência, transicionando para CLOSED.
     *
     * @throws IllegalStateException se não estiver no status RESOLVED
     */
    public void resolve() {
        if (currentStatus != IncidentStatus.SOLVED) {
            throw new IllegalStateException("Só é possível encerrar a partir do status RESOLVED, atual: " + currentStatus);
        }

        changeStatus(IncidentStatus.SOLVED);
    }

    /**
     * Altera o status da ocorrência e registra a transição no histórico.
     * Se o novo status for SOLVED, define automaticamente o timestamp de resolução.
     *
     * @param newStatus novo status da ocorrência
     * @throws IllegalArgumentException se o novo status for nulo
     */
    public void changeStatus(IncidentStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Novo status não pode ser nulo");
        }

        if (currentStatus != newStatus) {
            this.currentStatus = newStatus;
            statusHistory.put(newStatus, Instant.now().toEpochMilli());

            if (currentStatus == IncidentStatus.SOLVED) {
                this.solvedAt = Instant.now();
            }
        }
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

            recalculateIncidentCenter();
        }
    }

    /**
     * Recalcula o centro da ocorrência baseado na média das localizações dos reportes.
     * Chamado automaticamente quando um novo reporte é adicionado.
     */
    private void recalculateIncidentCenter() {
        if (reports.isEmpty()) {
            return;
        }

        double avgLat = reports.stream()
                .mapToDouble(r -> r.getReportedLocation().lat())
                .average()
                .orElse(0);

        double avgLon = reports.stream()
                .mapToDouble(r -> r.getReportedLocation().lon())
                .average()
                .orElse(0);

        this.centerLocation = new GeoPoint(avgLat, avgLon);
    }

    /**
     * Define a demanda para um tipo específico de recurso.
     *
     * @param type     tipo de recurso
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

    /**
     * Verifica se esta ocorrência continua ativa.
     *
     * @return true se ativa
     */
    public boolean isActive() {
        return currentStatus.isActive();
    }

    /**
     * Retorna a duração da ocorrência.
     *
     * @return duração
     */
    public Duration getDuration() {
        Instant end = solvedAt != null ? solvedAt : Instant.now();
        return Duration.between(createdAt, end);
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
}
