package com.suzano.backend.incident.dto;

import jakarta.validation.constraints.*;

/**
 * DTO para criacao de um novo incidente.
 * <p>
 * Recebe os dados de entrada da API e aplica validacoes.
 * A localizacao e fornecida como latitude/longitude separados.
 * <p>
 * Exemplo de payload:
 * <pre>
 * {
 *   "latitude": -23.5505,
 *   "longitude": -46.6333,
 *   "riskFactor": 3.5,
 *   "level": 3
 * }
 * </pre>
 *
 * @param latitude   latitude em graus decimais (-90 a 90)
 * @param longitude  longitude em graus decimais (-180 a 180)
 * @param riskFactor fator de risco calculado (0.0 a 5.0)
 * @param level      nivel de severidade (1 a 5)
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

        @NotNull(message = "Fator de risco e obrigatorio")
        @DecimalMin(value = "0.0", message = "Fator de risco deve ser >= 0")
        @DecimalMax(value = "5.0", message = "Fator de risco deve ser <= 5")
        Double riskFactor,

        @NotNull(message = "Nivel e obrigatorio")
        @Min(value = 1, message = "Nivel deve ser >= 1")
        @Max(value = 5, message = "Nivel deve ser <= 5")
        Integer level

) {
}
