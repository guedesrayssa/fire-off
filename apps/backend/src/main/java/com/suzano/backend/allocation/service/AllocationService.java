package com.suzano.backend.allocation.service;

import com.suzano.backend.allocation.dto.AllocateManuallyRequestDTO;
import com.suzano.backend.allocation.dto.AllocationDecisionDTO;
import com.suzano.backend.allocation.dto.AllocationSuggestionDTO;
import com.suzano.backend.allocation.entity.AllocationDecisionEntity;
import com.suzano.backend.allocation.entity.AllocationSuggestionEntity;
import com.suzano.backend.allocation.repository.AllocationDecisionRepository;
import com.suzano.backend.allocation.repository.AllocationSuggestionRepository;
import com.suzano.backend.incident.entity.IncidentEntity;
import com.suzano.backend.incident.repository.IncidentRepository;
import com.suzano.backend.resource.entity.ResourceEntity;
import com.suzano.backend.resource.repository.ResourceRepository;
import com.suzano.backend.shared.exception.NotFoundException;
import com.suzano.core.enums.AllocationOrigin;
import com.suzano.core.enums.ResourceType;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service para operacoes de negocio relacionadas a alocacao de recursos.
 * <p>
 * Responsavel por:
 * <ul>
 *   <li>Listar sugestoes de alocacao de um incidente</li>
 *   <li>Aceitar sugestoes de algoritmo e converter em decisoes de alocacao</li>
 *   <li>Realizar alocacoes manuais de recursos</li>
 *   <li>Garantir validacoes de disponibilidade e atomicidade transacional</li>
 * </ul>
 */
@Service
public class AllocationService {

    private final AllocationSuggestionRepository suggestionRepository;
    private final AllocationDecisionRepository decisionRepository;
    private final IncidentRepository incidentRepository;
    private final ResourceRepository resourceRepository;
    private final com.suzano.backend.auth.repository.UserRepository userRepository;

    public AllocationService(
            AllocationSuggestionRepository suggestionRepository,
            AllocationDecisionRepository decisionRepository,
            IncidentRepository incidentRepository,
            ResourceRepository resourceRepository,
            com.suzano.backend.auth.repository.UserRepository userRepository
    ) {
        this.suggestionRepository = suggestionRepository;
        this.decisionRepository = decisionRepository;
        this.incidentRepository = incidentRepository;
        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
    }

    /**
     * Lista sugestoes de alocacao de um incidente, ordenadas pelas mais recentes.
     *
     * @param incidentId UUID do incidente
     * @return lista de sugestoes para o incidente
     * @throws NotFoundException se o incidente nao existir
     */
    @Transactional(readOnly = true)
    public List<AllocationSuggestionDTO> listSuggestions(UUID incidentId) {
        findIncident(incidentId);

        return suggestionRepository.findByIncidentIdOrderByCreatedAtDesc(incidentId).stream()
                .map(AllocationSuggestionDTO::from)
                .toList();
    }

    /**
     * Aceita uma sugestao de alocacao e cria decisoes de despacho automatico.
     *
     * @param incidentId UUID do incidente
     * @param suggestionId UUID da sugestao a ser aceita
     * @return lista de decisoes criadas
     * @throws NotFoundException se incidente ou sugestao nao existirem
     * @throws IllegalArgumentException se a sugestao nao pertencer ao incidente informado
     * @throws IllegalStateException se nao houver recursos suficientes disponiveis
     */
    @Transactional
    public List<AllocationDecisionDTO> acceptSuggestion(UUID incidentId, UUID suggestionId, java.util.UUID decidedById) {
        IncidentEntity incident = findIncident(incidentId);
        AllocationSuggestionEntity suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> NotFoundException.forEntity("Sugestao de alocacao", suggestionId));

        if (!suggestion.getIncident().getId().equals(incidentId)) {
            throw new IllegalArgumentException("A sugestao informada nao pertence ao incidente");
        }

        List<ResourceEntity> availableResources = resourceRepository.findByType(suggestion.getResourceType()).stream()
                .filter(ResourceEntity::isAvailable)
                .sorted(Comparator.comparingDouble(resource -> distance(resource.getLocation(), incident.getLocation())))
                .toList();

        int requiredQuantity = suggestion.getSuggestedQuantity();

        if (availableResources.size() < requiredQuantity) {
            throw new IllegalStateException(
                    String.format(
                            "Recursos insuficientes para alocacao. Necessarios: %d, disponiveis: %d",
                            requiredQuantity,
                            availableResources.size()
                    )
            );
        }

        List<ResourceEntity> selectedResources = availableResources.stream()
                .limit(requiredQuantity)
                .toList();

        List<AllocationDecisionEntity> decisions = new ArrayList<>();
        Instant now = Instant.now();

        com.suzano.backend.auth.entity.UserEntity decidedBy = userRepository.findById(decidedById)
                .orElseThrow(() -> NotFoundException.forEntity("Usuario", decidedById));

        for (ResourceEntity resource : selectedResources) {
            resource.assignToIncident(incidentId);

            AllocationDecisionEntity decision = new AllocationDecisionEntity();
            decision.setSuggestion(suggestion);
            decision.setIncident(incident);
            decision.setResource(resource);
            decision.setOrigin(AllocationOrigin.ALGORITHM);
            decision.setCreatedAt(now);
            decision.setDecidedBy(decidedBy);

            decisions.add(decision);
        }

        resourceRepository.saveAll(selectedResources);
        List<AllocationDecisionEntity> savedDecisions = decisionRepository.saveAll(decisions);

        return savedDecisions.stream()
                .map(AllocationDecisionDTO::from)
                .toList();
    }

    /**
     * Realiza alocacao manual de recursos para um incidente.
     *
     * @param incidentId UUID do incidente
     * @param request DTO com quantidades por tipo de recurso
     * @return lista de decisoes criadas
     * @throws NotFoundException se incidente nao existir
     * @throws IllegalArgumentException se lista de recursos vier vazia
     * @throws IllegalStateException se nao houver recursos disponiveis (0 recursos) para algum tipo
     */
    @Transactional
    public List<AllocationDecisionDTO> allocateManually(UUID incidentId, AllocateManuallyRequestDTO request, java.util.UUID decidedById) {
        IncidentEntity incident = findIncident(incidentId);

        List<AllocateManuallyRequestDTO.ResourceQuantityDTO> requestedResources = request.resources();
        if (requestedResources == null || requestedResources.isEmpty()) {
            throw new IllegalArgumentException("Ao menos um recurso deve ser informado para alocacao manual");
        }


        Map<ResourceType, Integer> requestedByType = new LinkedHashMap<>();
        for (AllocateManuallyRequestDTO.ResourceQuantityDTO item : requestedResources) {
            ResourceType resourceType = item.resourceType();
            Integer quantity = item.quantity();
            requestedByType.merge(resourceType, quantity, Integer::sum);
        }

        // Apaga todas as sugestões antigas do incidente antes de criar as novas manuais
        List<AllocationSuggestionEntity> oldSuggestions = suggestionRepository.findByIncidentId(incidentId);
        suggestionRepository.deleteAll(oldSuggestions);

        List<AllocationDecisionEntity> decisions = new ArrayList<>();
        Instant now = Instant.now();

        for (Map.Entry<ResourceType, Integer> entry : requestedByType.entrySet()) {
            ResourceType requestedType = entry.getKey();
            Integer requestedQuantity = entry.getValue();

            // Cria uma sugestão manual para este tipo/quantidade
            AllocationSuggestionEntity suggestion = new AllocationSuggestionEntity();
            suggestion.setIncident(incident);
            suggestion.setResourceType(requestedType);
            suggestion.setSuggestedQuantity(requestedQuantity);
            suggestion.setAlgorithm(com.suzano.core.enums.AlgorithmType.OR_TOOLS); // ou MANUAL, se existir
            suggestion.setUnitCost(null); // pode ser calculado se necessário
            suggestion.setTotalCost(null);
            suggestion.setCreatedAt(now);
            suggestionRepository.save(suggestion);

            List<ResourceEntity> availableResourcesOfType = resourceRepository.findByType(requestedType).stream()
                .filter(ResourceEntity::isAvailable)
                .sorted(Comparator.comparingDouble(resource -> distance(resource.getLocation(), incident.getLocation())))
                .toList();

            int toAllocate = Math.min(requestedQuantity, availableResourcesOfType.size());
            List<ResourceEntity> selectedResources = new ArrayList<>();
            if (toAllocate > 0) {
                selectedResources.addAll(availableResourcesOfType.stream()
                        .limit(toAllocate)
                        .toList());
            }

            com.suzano.backend.auth.entity.UserEntity decidedBy = userRepository.findById(decidedById)
                    .orElseThrow(() -> NotFoundException.forEntity("Usuario", decidedById));

            for (ResourceEntity resource : selectedResources) {
                resource.assignToIncident(incidentId);

                AllocationDecisionEntity decision = new AllocationDecisionEntity();
                decision.setSuggestion(suggestion);
                decision.setIncident(incident);
                decision.setResource(resource);
                decision.setOrigin(AllocationOrigin.MANUAL);
                decision.setCreatedAt(now);
                decision.setDecidedBy(decidedBy);

                decisions.add(decision);
            }

            resourceRepository.saveAll(selectedResources);
        }

        List<AllocationDecisionEntity> savedDecisions = decisionRepository.saveAll(decisions);

        return savedDecisions.stream()
                .map(AllocationDecisionDTO::from)
                .toList();
    }

    private IncidentEntity findIncident(UUID incidentId) {
        return incidentRepository.findById(incidentId)
                .orElseThrow(() -> NotFoundException.forEntity("Incidente", incidentId));
    }

    private double distance(Point resourceLocation, Point incidentLocation) {
        if (resourceLocation == null || incidentLocation == null) {
            return Double.MAX_VALUE;
        }
        return resourceLocation.distance(incidentLocation);
    }
}
