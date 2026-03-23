package com.suzano.backend.base.dto;

import com.suzano.backend.base.entity.BaseStationEntity;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO de resposta com dados de uma base de operacao.
 *
 * @param id identificador unico
 * @param name nome da base
 * @param latitude coordenada latitude
 * @param longitude coordenada longitude
 * @param createdAt data de criacao
 */
public record BaseStationResponseDTO(
        UUID id,
        String name,
        Double latitude,
        Double longitude,
        Instant createdAt
) {
    /**
     * Converte entidade para DTO.
     *
     * @param entity entidade JPA
     * @return DTO preenchido
     */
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
