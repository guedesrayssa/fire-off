package com.suzano.backend.productiveunit.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO de requisicao para criacao de unidade produtiva.
 *
 * @param name nome da unidade (obrigatorio)
 * @param code codigo unico da unidade (obrigatorio)
 * @param latitude coordenada latitude (-90 a 90)
 * @param longitude coordenada longitude (-180 a 180)
 * @param areaHectares area em hectares (deve ser positivo)
 */
public record CreateProductiveUnitRequestDTO(
        @NotBlank String name,
        @NotBlank String code,
        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,
        @NotNull @Positive Double areaHectares
) {
}
