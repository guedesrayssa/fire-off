package com.suzano.backend.resource.dto;

import com.suzano.backend.resource.entity.ResourceEntity;
import com.suzano.core.enums.OperationalStatus;
import com.suzano.core.enums.ResourceType;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO de resposta com dados de um recurso de combate a incendio.
 *
 * @param id identificador unico
 * @param name nome do recurso
 * @param type tipo do recurso (BRIGADE, TRUCK, etc)
 * @param typeDisplayName nome amigavel do tipo
 * @param status status operacional atual
 * @param statusDisplayName nome amigavel do status
 * @param latitude coordenada latitude
 * @param longitude coordenada longitude
 * @param baseStationId ID da base onde o recurso esta alocado
 * @param assignedIncidentId ID do incidente atribuido (se houver)
 * @param lastStatusChange data da ultima mudanca de status
 * @param createdAt data de criacao
 */
public record ResourceResponseDTO(
        UUID id,
        String name,
        ResourceType type,
        String typeDisplayName,
        OperationalStatus status,
        String statusDisplayName,
        Double latitude,
        Double longitude,
        UUID baseStationId,
        UUID assignedIncidentId,
        Instant lastStatusChange,
        Instant createdAt
) {
    /**
     * Converte entidade para DTO.
     *
     * @param entity entidade JPA
     * @return DTO preenchido
     */
    public static ResourceResponseDTO from(ResourceEntity entity) {
        Double latitude = null;
        Double longitude = null;

        if (entity.getLocation() != null) {
            latitude = entity.getLocation().getY();
            longitude = entity.getLocation().getX();
        }

        return new ResourceResponseDTO(
                entity.getId(),
                entity.getName(),
                entity.getType(),
                entity.getType().getDisplayName(),
                entity.getStatus(),
                entity.getStatus().getDisplayName(),
                latitude,
                longitude,
                entity.getBaseStationId(),
                entity.getAssignedIncidentId(),
                entity.getLastStatusChange(),
                entity.getCreatedAt()
        );
    }
}
