package com.suzano.backend.resource.dto;

import com.suzano.core.enums.ResourceType;
import jakarta.validation.constraints.*;

import java.util.UUID;

/**
 * DTO de requisicao para criacao de recurso.
 *
 * @param name nome do recurso (obrigatorio)
 * @param type tipo do recurso (obrigatorio)
 * @param latitude coordenada latitude (-90 a 90)
 * @param longitude coordenada longitude (-180 a 180)
 * @param baseStationId ID da base onde o recurso sera alocado
 */
public record CreateResourceRequestDTO(
        @NotBlank String name,
        @NotNull ResourceType type,
        @NotNull @Min(-90) @Max(90) Double latitude,
        @NotNull @Min(-180) @Max(180) Double longitude,
        @NotNull UUID baseStationId
) {}
