package com.suzano.backend.incident.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateIncidentRequestDTO(

        @NotBlank(message = "Localização é obrigatória")
        String location

) {
}
