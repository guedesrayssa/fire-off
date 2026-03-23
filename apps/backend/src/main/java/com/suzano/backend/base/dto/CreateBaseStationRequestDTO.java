package com.suzano.backend.base.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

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
