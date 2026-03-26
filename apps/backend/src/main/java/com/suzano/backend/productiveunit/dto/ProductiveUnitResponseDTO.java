package com.suzano.backend.productiveunit.dto;

import com.suzano.backend.productiveunit.entity.ProductiveUnitEntity;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO de resposta com dados de uma unidade produtiva.
 *
 * @param id identificador unico
 * @param name nome da unidade
 * @param code codigo unico da unidade
 * @param latitude coordenada latitude
 * @param longitude coordenada longitude
 * @param areaHectares area em hectares
 * @param createdAt data de criacao
 */
public record ProductiveUnitResponseDTO(
        UUID id,
        String name,
        String code,
        Double latitude,
        Double longitude,
        Double areaHectares,
        Instant createdAt
) {
    /**
     * Converte entidade para DTO.
     *
     * @param entity entidade JPA
     * @return DTO preenchido
     */
    public static ProductiveUnitResponseDTO from(ProductiveUnitEntity entity) {
        return new ProductiveUnitResponseDTO(
                entity.getId(),
                entity.getName(),
                entity.getCode(),
                entity.getLocation().getY(),
                entity.getLocation().getX(),
                entity.getAreaHectares(),
                entity.getCreatedAt()
        );
    }
}
