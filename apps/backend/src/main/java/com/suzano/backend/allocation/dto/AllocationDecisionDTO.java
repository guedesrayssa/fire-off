package com.suzano.backend.allocation.dto;

import com.suzano.backend.allocation.entity.AllocationDecisionEntity;
import com.suzano.core.enums.AllocationOrigin;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO para resposta de decisoes de alocacao.
 * <p>
 * Transforma a entidade AllocationDecisionEntity em um objeto de resposta
 * com dados formatados para consumo pela API.
 * <p>
 * Exemplo de payload:
 * <pre>
 * {
 *   "id": "770e8400-e29b-41d4-a716-446655440002",
 *   "suggestionId": "550e8400-e29b-41d4-a716-446655440000",
 *   "incidentId": "660e8400-e29b-41d4-a716-446655440001",
 *   "resourceId": "880e8400-e29b-41d4-a716-446655440003",
 *   "resourceName": "Caminhao AABB 01",
 *   "origin": "ALGORITHM",
 *   "originDisplayName": "Algoritmo",
 *   "createdAt": "2026-03-23T10:32:00Z"
 * }
 * </pre>
 *
 * @param id UUID unico da decisao de alocacao
 * @param suggestionId UUID da sugestao de alocacao associada (pode ser nula para alocacoes manuais)
 * @param incidentId UUID do incidente associado
 * @param resourceId UUID do recurso alocado
 * @param resourceName nome do recurso alocado
 * @param origin origem da decisao (ALGORITHM ou MANUAL)
 * @param originDisplayName nome de exibicao da origem
 * @param createdAt data e hora de criacao da decisao
 */
public record AllocationDecisionDTO(
        UUID id,
        UUID suggestionId,
        UUID incidentId,
        UUID resourceId,
        String resourceName,
        AllocationOrigin origin,
        String originDisplayName,
        Instant createdAt
) {
    /**
     * Converte uma entidade AllocationDecisionEntity em um DTO.
     *
     * @param entity entidade de decisao de alocacao
     * @return DTO preenchido com dados da entidade
     */
    public static AllocationDecisionDTO from(AllocationDecisionEntity entity) {
        UUID suggestionId = entity.getSuggestion() != null ? entity.getSuggestion().getId() : null;

        return new AllocationDecisionDTO(
                entity.getId(),
                suggestionId,
                entity.getIncident().getId(),
                entity.getResource().getId(),
                entity.getResource().getName(),
                entity.getOrigin(),
                entity.getOrigin().getLabel(),
                entity.getDecidedAt()
        );
    }
}
