package com.suzano.backend.incident.dto;

import com.suzano.core.enums.ReportSource;
import jakarta.validation.constraints.*;

import java.util.List;

/**
 * DTO para criacao de um novo incidente.
 * <p>
 * Recebe os dados de entrada da API e aplica validacoes.
 * O riskFactor e level sao calculados posteriormente pelo modulo risk.
 * <p>
 * Exemplo de payload:
 * <pre>
 * {
 *   "latitude": -23.5505,
 *   "longitude": -46.6333,
 *   "sources": ["SATELLITE", "TOWER"],
 *   "confirmed": false
 * }
 * </pre>
 *
 * @param latitude  latitude em graus decimais (-90 a 90)
 * @param longitude longitude em graus decimais (-180 a 180)
 * @param sources   lista de fontes que reportaram o incidente
 * @param confirmed se o incidente foi confirmado em campo
 */
public record CreateIncidentRequestDTO(

        @NotNull(message = "Latitude e obrigatoria")
        @Min(value = -90, message = "Latitude deve ser >= -90")
        @Max(value = 90, message = "Latitude deve ser <= 90")
        Double latitude,

        @NotNull(message = "Longitude e obrigatoria")
        @Min(value = -180, message = "Longitude deve ser >= -180")
        @Max(value = 180, message = "Longitude deve ser <= 180")
        Double longitude,

        @NotNull(message = "Ao menos uma fonte de reporte e obrigatoria")
        @NotEmpty(message = "Ao menos uma fonte de reporte e obrigatoria")
        List<ReportSource> sources,

        @NotNull(message = "Campo confirmed e obrigatorio")
        Boolean confirmed

) {
}
