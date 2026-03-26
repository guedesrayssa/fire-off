package com.suzano.backend.allocation.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * DTO para requisicao de aceitacao de uma sugestao de alocacao.
 * <p>
 * Recebe o ID da sugestao que sera aceita e aplicada ao incidente.
 * <p>
 * Exemplo de payload:
 * <pre>
 * {
 *   "suggestionId": "550e8400-e29b-41d4-a716-446655440000"
 * }
 * </pre>
 *
 * @param suggestionId UUID da sugestao de alocacao a ser aceita
 */
public record AcceptAllocationRequestDTO(
        @NotNull(message = "ID da sugestao de alocacao e obrigatorio")
        UUID suggestionId
) {
}
