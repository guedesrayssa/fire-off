package com.suzano.backend.allocation.dto;

import com.suzano.core.enums.ResourceType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

/**
 * DTO para requisicao de alocacao manual de recursos.
 * <p>
 * Recebe as quantidades por tipo de recurso que o operador deseja alocar
 * ao incidente, sem usar sugestoes de algoritmo.
 * <p>
 * Exemplo de payload:
 * <pre>
 * {
 *   "resources": [
 *     {
 *       "resourceType": "WATER_TRUCK",
 *       "quantity": 2
 *     },
 *     {
 *       "resourceType": "UTILITY_VEHICLE",
 *       "quantity": 4
 *     }
 *   ]
 * }
 * </pre>
 *
 * @param resources lista de quantidades por tipo de recurso
 */
public record AllocateManuallyRequestDTO(
        @NotNull(message = "Lista de recursos e obrigatoria")
        @NotEmpty(message = "Ao menos um recurso deve ser especificado")
        List<ResourceQuantityDTO> resources
) {

    /**
     * Item de alocacao manual com tipo e quantidade.
     *
     * @param resourceType tipo de recurso a ser alocado
     * @param quantity quantidade solicitada para o tipo
     */
    public record ResourceQuantityDTO(
            @NotNull(message = "Tipo de recurso e obrigatorio")
            ResourceType resourceType,

            @NotNull(message = "Quantidade e obrigatoria")
            @Positive(message = "Quantidade deve ser maior que zero")
            Integer quantity
    ) {
    }
}
