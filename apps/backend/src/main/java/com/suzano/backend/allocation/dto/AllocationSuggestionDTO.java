package com.suzano.backend.allocation.dto;

import com.suzano.backend.allocation.entity.AllocationSuggestionEntity;
import com.suzano.core.enums.AlgorithmType;
import com.suzano.core.enums.ResourceType;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO para resposta de sugestoes de alocacao.
 * <p>
 * Transfoma a entidade AllocationSuggestionEntity em um objeto de resposta
 * com dados formatados para consumo pela API.
 * <p>
 * Exemplo de payload:
 * <pre>
 * {
 *   "id": "550e8400-e29b-41d4-a716-446655440000",
 *   "incidentId": "660e8400-e29b-41d4-a716-446655440001",
 *   "resourceType": "PERSONNEL",
 *   "resourceTypeDisplayName": "Pessoal",
 *   "suggestedQuantity": 5,
 *   "algorithm": "NETWORK_SIMPLEX",
 *   "algorithmDisplayName": "Network Simplex",
 *   "unitCost": 100.50,
 *   "totalCost": 502.50,
 *   "createdAt": "2026-03-23T10:30:00Z"
 * }
 * </pre>
 *
 * @param id UUID unico da sugestao de alocacao
 * @param incidentId UUID do incidente associado
 * @param resourceType tipo de recurso sugerido
 * @param resourceTypeDisplayName nome de exibicao do tipo de recurso
 * @param suggestedQuantity quantidade de recursos sugerida
 * @param algorithm tipo de algoritmo utilizado para gerar a sugestao
 * @param algorithmDisplayName nome de exibicao do algoritmo
 * @param unitCost custo unitario do recurso
 * @param totalCost custo total da sugestao (unitCost * suggestedQuantity)
 * @param createdAt data e hora de criacao da sugestao
 */
public record AllocationSuggestionDTO(
        UUID id,
        UUID incidentId,
        ResourceType resourceType,
        String resourceTypeDisplayName,
        Integer suggestedQuantity,
        AlgorithmType algorithm,
        String algorithmDisplayName,
        Double unitCost,
        Double totalCost,
        Instant createdAt
) {
    /**
     * Converte uma entidade AllocationSuggestionEntity em um DTO.
     *
     * @param entity entidade de sugestao de alocacao
     * @return DTO preenchido com dados da entidade
     */
    public static AllocationSuggestionDTO from(AllocationSuggestionEntity entity) {
        return new AllocationSuggestionDTO(
                entity.getId(),
                entity.getIncident().getId(),
                entity.getResourceType(),
                entity.getResourceType().getDisplayName(),
                entity.getSuggestedQuantity(),
                entity.getAlgorithm(),
                entity.getAlgorithm().getDisplayName(),
                entity.getUnitCost(),
                entity.getTotalCost(),
                entity.getCreatedAt()
        );
    }
}
