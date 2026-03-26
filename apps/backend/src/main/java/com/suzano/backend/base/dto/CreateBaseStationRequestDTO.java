package com.suzano.backend.base.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de requisicao para criacao de base de operacao.
 *
 * @param name nome da base (obrigatorio)
 * @param latitude coordenada latitude (-90 a 90)
 * @param longitude coordenada longitude (-180 a 180)
 */
public record CreateBaseStationRequestDTO(
        @NotBlank(message = "Nome e obrigatorio")
        String name,

        @NotNull(message = "Latitude e obrigatoria")
        @DecimalMin(value = "-90.0", message = "Latitude deve ser >= -90")
        @DecimalMax(value = "90.0", message = "Latitude deve ser <= 90")
        Double latitude,

        @NotNull(message = "Longitude e obrigatoria")
        @DecimalMin(value = "-180.0", message = "Longitude deve ser >= -180")
        @DecimalMax(value = "180.0", message = "Longitude deve ser <= 180")
        Double longitude
) {}
