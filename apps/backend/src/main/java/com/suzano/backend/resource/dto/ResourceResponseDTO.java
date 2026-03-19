package com.suzano.backend.resource.dto;

import com.suzano.backend.resource.entity.ResourceEntity;
import com.suzano.core.enums.OperationalStatus;
import com.suzano.core.enums.ResourceType;

import java.time.Instant;
import java.util.UUID;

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
