package com.suzano.backend.baseStation.dto;

import com.suzano.backend.baseStation.entity.BaseStationEntity;

import java.time.Instant;
import java.util.UUID;

public record BaseStationResponseDTO(
        UUID id,
        String name,
        Double latitude,
        Double longitude,
        Instant createdAt
) {
    public static BaseStationResponseDTO from(BaseStationEntity entity) {
        Double latitude = null;
        Double longitude = null;

        if (entity.getLocation() != null) {
            latitude = entity.getLocation().getY();
            longitude = entity.getLocation().getX();
        }

        return new BaseStationResponseDTO(
                entity.getId(),
                entity.getName(),
                latitude,
                longitude,
                entity.getCreatedAt()
        );
    }
}
