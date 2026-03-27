package com.suzano.backend.incident.dto;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.suzano.backend.incident.entity.IncidentEntity;
import com.suzano.backend.incident.entity.SimulacaoProductiveUnitEntity;
import com.suzano.core.enums.IncidentStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * DTO de resposta para incidentes.
 * <p>
 * Expoe os dados do incidente para a API sem expor a entidade JPA diretamente.
 * Converte o Point do PostGIS para latitude/longitude separados.
 * <p>
 * Exemplo de resposta:
 * <pre>
 * {
 *   "id": "550e8400-e29b-41d4-a716-446655440000",
 *   "latitude": -23.5505,
 *   "longitude": -46.6333,
 *   "riskFactor": 3.5,
 *   "level": 3,
 *   "status": "OPEN",
 *   "statusDisplayName": "Aberta",
 *   "confirmed": false,
 *   "createdAt": "2025-03-19T10:30:00Z",
 *   "solvedAt": null
 * }
 * </pre>
 */
public record IncidentResponseDTO(
        UUID id,
        Double latitude,
        Double longitude,
        Double riskFactor,
        Integer level,
        IncidentStatus status,
        String statusDisplayName,
        Boolean confirmed,
        Double estimatedAreaHectares,
        ProductiveUnitView productiveUnit,
        UUID createdBy,
        Instant createdAt,
        Instant solvedAt,
        List<StatusHistoryEntry> statusHistory,
        String demandSummary,
        Integer allocatedResourcesCount

) {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().findAndRegisterModules();
    private static final TypeReference<List<StatusHistoryEntry>> STATUS_HISTORY_TYPE = new TypeReference<>() {
    };

    /**
     * Converte uma entidade JPA para o DTO de resposta.
     * <p>
     * Extrai latitude (Y) e longitude (X) do Point do PostGIS.
     *
     * @param entity entidade JPA do incidente
     * @return DTO de resposta
     */
    public static IncidentResponseDTO from(IncidentEntity entity) {
        return from(entity, null, 0);
    }

    public static IncidentResponseDTO from(IncidentEntity entity, String demandSummary, Integer allocatedResourcesCount) {
        Double latitude = null;
        Double longitude = null;

        if (entity.getLocation() != null) {
            latitude = entity.getLocation().getY();
            longitude = entity.getLocation().getX();
        }

        IncidentStatus status = entity.getStatus();
        String statusDisplayName = (status != null) ? status.getDisplayName() : "N/D";

        return new IncidentResponseDTO(
                entity.getId(),
                latitude,
                longitude,
                entity.getRiskFactor(),
                entity.getLevel(),
                status,
                statusDisplayName,
                entity.getConfirmed(),
                entity.getEstimatedAreaHectares(),
                ProductiveUnitView.from(entity.getProductiveUnit()),
                entity.getCreatedBy(),
                entity.getCreatedAt(),
                entity.getSolvedAt(),
                parseStatusHistory(entity.getStatusHistory()),
                demandSummary,
                allocatedResourcesCount
        );
    }

    public static List<StatusHistoryEntry> parseStatusHistory(String statusHistory) {
        if (statusHistory == null || statusHistory.isBlank()) {
            return List.of();
        }

        try {
            return OBJECT_MAPPER.readValue(statusHistory, STATUS_HISTORY_TYPE);
        } catch (Exception ex) {
            // Em vez de quebrar a aplicação (500), apenas logamos e retornamos lista vazia
            System.err.println("Erro ao converter statusHistory: " + ex.getMessage());
            return List.of();
        }
    }

    /**
     * View simplificada da unidade produtiva vinculada ao incidente.
     *
     * @param id identificador da unidade
     * @param name nome da unidade
     * @param code codigo unico da unidade
     * @param areaHectares area em hectares
     */
    public record ProductiveUnitView(
            UUID id,
            String name,
            String code,
            Double areaHectares
    ) {
        /**
         * Converte entidade para view.
         *
         * @param entity entidade JPA (pode ser null)
         * @return view ou null se entidade for null
         */
        public static ProductiveUnitView from(SimulacaoProductiveUnitEntity entity) {
            if (entity == null) {
                return null;
            }

            return new ProductiveUnitView(
                    entity.getId(),
                    entity.getName(),
                    entity.getCode(),
                    entity.getAreaHectares()
            );
        }
    }

    /**
     * Entrada no historico de transicao de status.
     *
     * @param from status anterior (null se criacao)
     * @param to novo status
     * @param changedAt timestamp da transicao
     */
    public record StatusHistoryEntry(
            IncidentStatus from,
            IncidentStatus to,
            Instant changedAt
    ) {
    }
}
