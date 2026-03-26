package com.suzano.backend.incident.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * DTO de requisicao para atualizacao de incidente.
 *
 * @param latitude coordenada latitude (-90 a 90)
 * @param longitude coordenada longitude (-180 a 180)
 * @param level nivel de severidade (1 a 5)
 * @param confirmed se foi verificado em campo
 * @param estimatedAreaHectares area estimada do incendio
 * @param productiveUnitId ID da unidade produtiva (opcional)
 */
public record UpdateIncidentRequestDTO(

        @NotNull(message = "Latitude e obrigatoria")
        @DecimalMin(value = "-90.0", message = "Latitude deve ser >= -90")
        @DecimalMax(value = "90.0", message = "Latitude deve ser <= 90")
        Double latitude,

        @NotNull(message = "Longitude e obrigatoria")
        @DecimalMin(value = "-180.0", message = "Longitude deve ser >= -180")
        @DecimalMax(value = "180.0", message = "Longitude deve ser <= 180")
        Double longitude,

        @NotNull(message = "Nivel e obrigatorio")
        @Min(value = 1, message = "Nivel deve ser >= 1")
        @Max(value = 5, message = "Nivel deve ser <= 5")
        Integer level,

        @NotNull(message = "Campo confirmed e obrigatorio")
        Boolean confirmed,

        @DecimalMin(value = "0.0", message = "Area estimada deve ser maior ou igual a zero")
        Double estimatedAreaHectares,

        UUID productiveUnitId
) {
}
