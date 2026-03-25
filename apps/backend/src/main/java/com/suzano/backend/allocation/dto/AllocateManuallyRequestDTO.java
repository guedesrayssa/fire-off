package com.suzano.backend.allocation.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * DTO para requisicao de alocacao manual de recursos.
 * <p>
 * Recebe uma lista de UUIDs de recursos que serao alocados manualmente
 * ao incidente, sem usar sugestoes de algoritmo.
 * <p>
 * Exemplo de payload:
 * <pre>
 * {
 *   "resourceIds": [
 *     "880e8400-e29b-41d4-a716-446655440003",
 *     "990e8400-e29b-41d4-a716-446655440004"
 *   ]
 * }
 * </pre>
 *
 * @param resourceIds lista de UUIDs dos recursos a serem alocados manualmente
 */
public record AllocateManuallyRequestDTO(
        @NotNull(message = "Lista de IDs de recursos e obrigatoria")
        @NotEmpty(message = "Ao menos um recurso deve ser especificado")
        List<UUID> resourceIds
) {
}
