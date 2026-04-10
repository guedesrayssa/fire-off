package com.suzano.backend.allocation.service;
import com.suzano.graph.solver.MinCostFlowSolver;
import com.suzano.graph.solver.MinCostFlowSolverFactory;
import com.suzano.graph.solver.model.SolverType;
import com.suzano.graph.solver.model.FlowSolution;
import com.suzano.graph.solver.model.FlowAssignment;
import com.suzano.graph.flow.Graph;
import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.domain.resource.Resource;
import com.suzano.graph.clustering.ProximityResourceCluster;
import com.suzano.graph.clustering.ResourceCluster;
import com.suzano.core.domain.fire.Incident;
import com.suzano.core.enums.AlgorithmType;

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
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ResourceType;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.suzano.backend.config.service.DemandByLevelService;
import com.suzano.backend.config.service.AlgorithmConfigurationService;
import com.suzano.backend.config.dto.DemandByLevelDTO;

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
    private final DemandByLevelService demandByLevelService;
    private final AlgorithmConfigurationService algorithmConfigurationService;
    private final com.suzano.backend.incident.service.IncidentService incidentService;

    public AllocationService(
            AllocationSuggestionRepository suggestionRepository,
            AllocationDecisionRepository decisionRepository,
            IncidentRepository incidentRepository,
            ResourceRepository resourceRepository,
            com.suzano.backend.auth.repository.UserRepository userRepository,
            DemandByLevelService demandByLevelService,
            AlgorithmConfigurationService algorithmConfigurationService,
            com.suzano.backend.incident.service.IncidentService incidentService
    ) {
        this.suggestionRepository = suggestionRepository;
        this.decisionRepository = decisionRepository;
        this.incidentRepository = incidentRepository;
        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
        this.demandByLevelService = demandByLevelService;
        this.algorithmConfigurationService = algorithmConfigurationService;
        this.incidentService = incidentService;
    }
    /**
     * Gera sugestões automáticas de alocação para um incidente, usando o algoritmo configurado no banco.
     * Remove sugestões anteriores do mesmo algoritmo antes de criar novas.
     * @param incidentId UUID do incidente
     */
    @Transactional
    public void generateSuggestionsForIncident(UUID incidentId) {
        var configured = algorithmConfigurationService.getConfiguration().algorithmType();
        generateSuggestionsForIncident(incidentId, configured);
    }

    /**
     * Gera sugestões de alocação para TODOS os incidentes em WAITING_OPERATOR,
     * otimizando o balanceamento global de recursos entre todas as ocorrências.
     *
     * Usa custo da modelagem: c = α·T̂ + β·(1 - R̂)
     */
    @Transactional
    public void generateSuggestionsForAllPending() {
        var configured = algorithmConfigurationService.getConfiguration().algorithmType();
        generateSuggestionsForAllPending(configured);
    }

    /**
     * Gera sugestões de alocação para TODOS os incidentes em WAITING_OPERATOR,
     * usando o algoritmo informado. Remove sugestões anteriores sem decisões associadas.
     *
     * @param algorithmType Algoritmo a ser utilizado
     */
    @Transactional
    public void generateSuggestionsForAllPending(AlgorithmType algorithmType) {
        org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AllocationService.class);

        // 1. Buscar todos os incidentes aguardando operador
        List<IncidentEntity> pendingIncidents = incidentRepository.findByStatus(IncidentStatus.WAITING_OPERATOR);

        if (pendingIncidents.isEmpty()) {
            log.info("Nenhum incidente WAITING_OPERATOR encontrado para gerar sugestões");
            return;
        }

        log.info("Gerando sugestões globais para {} incidentes WAITING_OPERATOR", pendingIncidents.size());

        // 2. Remover sugestões anteriores sem decisões para TODOS os incidentes pendentes
        for (IncidentEntity incident : pendingIncidents) {
            List<AllocationSuggestionEntity> oldSuggestions = suggestionRepository
                    .findByIncidentIdAndAlgorithm(incident.getId(), algorithmType);
            List<AllocationSuggestionEntity> deletable = oldSuggestions.stream()
                    .filter(s -> decisionRepository.findBySuggestionId(s.getId()).isEmpty())
                    .toList();
            suggestionRepository.deleteAll(deletable);
        }

        // 3. Buscar recursos disponíveis
        List<ResourceEntity> availableResources = resourceRepository.findAll().stream()
                .filter(ResourceEntity::isAvailable)
                .toList();

        // 4. Converter ResourceEntity → core Resource
        List<Resource> coreResources = new ArrayList<>();
        for (ResourceEntity entity : availableResources) {
            org.locationtech.jts.geom.Point jtsPoint = entity.getLocation();
            com.suzano.core.geo.GeoPoint geoPoint = jtsPoint != null
                    ? new com.suzano.core.geo.GeoPoint(jtsPoint.getY(), jtsPoint.getX())
                    : null;
            Resource coreResource = new Resource(entity.getId().toString(), entity.getType());
            coreResource.setLocation(geoPoint);
            coreResources.add(coreResource);
        }

        // 5. Converter IncidentEntity → core Incident (com riskFactor real)
        com.suzano.core.domain.organization.Farm fakeFarm = new com.suzano.core.domain.organization.Farm(1, "FAKE");
        // Mapeamento para vincular core Incident → IncidentEntity (por índice na lista)
        Map<Integer, IncidentEntity> coreIdToEntity = new LinkedHashMap<>();
        List<Incident> coreIncidents = new ArrayList<>();

        for (int i = 0; i < pendingIncidents.size(); i++) {
            IncidentEntity entity = pendingIncidents.get(i);
            org.locationtech.jts.geom.Point jtsPoint = entity.getLocation();
            com.suzano.core.geo.GeoPoint geoPoint = new com.suzano.core.geo.GeoPoint(
                    jtsPoint.getY(), jtsPoint.getX()
            );
            int coreId = i + 1; // IDs sequenciais para o core
            double riskFactor = entity.getRiskFactor() != null ? entity.getRiskFactor() : 0.0;
            int level = entity.getLevel() != null ? entity.getLevel() : 1;

            Incident coreIncident = new Incident(
                    coreId, fakeFarm, geoPoint,
                    com.suzano.core.enums.IncidentStatus.IN_PROGRESS,
                    level, riskFactor
            );
            coreIncidents.add(coreIncident);
            coreIdToEntity.put(coreId, entity);
        }

        // 6. Selecionar solver
        SolverType solverType = switch (algorithmType) {
            case NETWORK_SIMPLEX -> SolverType.NETWORK_SIMPLEX;
            case SUCCESSIVE_SHORTEST_PATH -> SolverType.SSP;
            case OR_TOOLS -> SolverType.OR_TOOLS;
        };

        // 7. Para cada tipo de recurso, executar o algoritmo com TODOS os incidentes
        for (ResourceType resourceType : ResourceType.values()) {
            // 7.1 Calcular demanda total por incidente para este tipo
            Map<Incident, Integer> demandPerIncident = new LinkedHashMap<>();
            int totalDemand = 0;
            for (int i = 0; i < coreIncidents.size(); i++) {
                Incident coreIncident = coreIncidents.get(i);
                IncidentEntity entity = coreIdToEntity.get(coreIncident.getId());
                List<DemandByLevelDTO> demandsForLevel = demandByLevelService.getDemandsByLevel(entity.getLevel());
                int demandForType = demandsForLevel.stream()
                        .filter(d -> d.resourceType() == resourceType)
                        .mapToInt(DemandByLevelDTO::quantity)
                        .findFirst()
                        .orElse(0);
                if (demandForType > 0) {
                    demandPerIncident.put(coreIncident, demandForType);
                    totalDemand += demandForType;
                }
            }

            if (totalDemand <= 0) continue;

            // 7.2 Filtrar recursos deste tipo
            List<Resource> resourcesOfType = coreResources.stream()
                    .filter(r -> r.getType() == resourceType)
                    .toList();

            if (resourcesOfType.isEmpty()) continue;

            // 7.3 Clusterizar recursos deste tipo
            ResourceCluster clusterer = new ProximityResourceCluster();
            List<DynamicResourceCluster> clustersOfType = clusterer.cluster(resourcesOfType);

            if (clustersOfType.isEmpty()) continue;

            // 7.4 Filtrar apenas incidentes com demanda para este tipo
            List<Incident> incidentsWithDemand = new ArrayList<>(demandPerIncident.keySet());

            // 7.5 Construir grafo multi-sink
            Graph graph = new Graph(clustersOfType, incidentsWithDemand);

            // 7.6 Buscar pesos α (distance) e β (severity) da configuração
            Map<String, Double> weights = algorithmConfigurationService.getConfiguration().weights();
            double alpha = weights != null && weights.containsKey("distance") ? weights.get("distance") : 1.0;
            double beta = weights != null && weights.containsKey("severity") ? weights.get("severity") : 1.0;

            // 7.7 Calcular tempos de resposta brutos para normalização min-max
            double tMin = Double.MAX_VALUE;
            double tMax = Double.MIN_VALUE;
            double[][] rawTimes = new double[clustersOfType.size()][incidentsWithDemand.size()];
            for (int ci = 0; ci < clustersOfType.size(); ci++) {
                for (int ii = 0; ii < incidentsWithDemand.size(); ii++) {
                    double t = clustersOfType.get(ci).estimateResponseTimeMinutes(incidentsWithDemand.get(ii).getCenterLocation());
                    rawTimes[ci][ii] = t;
                    if (t < tMin) tMin = t;
                    if (t > tMax) tMax = t;
                }
            }
            double tRange = tMax - tMin;

            // 7.8 Supply dos clusters + arcos com custo: c = α·T̂ + β·(1 - R̂)
            int totalAvailableSupply = 0;
            for (int ci = 0; ci < clustersOfType.size(); ci++) {
                DynamicResourceCluster cluster = clustersOfType.get(ci);
                int count = cluster.getResourceCount();
                graph.setSupply(cluster, count);
                totalAvailableSupply += count;
                for (int ii = 0; ii < incidentsWithDemand.size(); ii++) {
                    Incident inc = incidentsWithDemand.get(ii);
                    double tNorm = tRange > 0 ? (rawTimes[ci][ii] - tMin) / tRange : 0.0;
                    double rNorm = Math.min(inc.getRiskFactor() / 5.0, 1.0);
                    double cost = alpha * tNorm + beta * (1.0 - rNorm);
                    graph.addArc(cluster, inc, cost, count);
                }
            }

            // 7.9 Demanda por incidente (limitada pelo supply global disponível)
            int remainingSupply = totalAvailableSupply;
            // Ordenar por risco decrescente para que, se supply < demand, os de maior risco tenham prioridade
            List<Incident> sortedByRisk = new ArrayList<>(incidentsWithDemand);
            sortedByRisk.sort((a, b) -> Double.compare(b.getRiskFactor(), a.getRiskFactor()));

            for (Incident inc : sortedByRisk) {
                int wanted = demandPerIncident.get(inc);
                int actual = Math.min(wanted, remainingSupply);
                graph.setDemand(inc, actual);
                remainingSupply -= actual;
            }

            // 7.10 Executar solver
            MinCostFlowSolver solver = MinCostFlowSolverFactory.create(solverType);
            FlowSolution solution = solver.solve(graph);

            // 7.11 Persistir sugestões por incidente
            for (FlowAssignment assignment : solution.assignments()) {
                if (assignment.flow() > 0 && assignment.incident() != null) {
                    Incident coreInc = assignment.incident();
                    IncidentEntity incidentEntity = coreIdToEntity.get(coreInc.getId());
                    if (incidentEntity == null) continue;

                    AllocationSuggestionEntity suggestion = new AllocationSuggestionEntity();
                    suggestion.setIncident(incidentEntity);
                    suggestion.setResourceType(resourceType);
                    suggestion.setSuggestedQuantity(assignment.flow());
                    suggestion.setAlgorithm(algorithmType);
                    suggestion.setUnitCost(assignment.unitCost());
                    suggestion.setTotalCost(assignment.cost());
                    suggestion.setCreatedAt(Instant.now());
                    suggestionRepository.save(suggestion);
                }
            }

            log.info("Tipo {}: demanda_total={}, supply={}, alocado pelo solver",
                    resourceType, totalDemand, totalAvailableSupply);
        }

        log.info("Sugestões globais geradas para {} incidentes", pendingIncidents.size());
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
     * Gera sugestões automáticas de alocação para um incidente, usando o algoritmo informado.
     * Remove sugestões anteriores do mesmo algoritmo antes de criar novas.
     *
     * IMPORTANTE: Executa o algoritmo separadamente para cada tipo de recurso,
     * respeitando a demanda configurada por nível de risco.
     *
     * @param incidentId UUID do incidente
     * @param algorithmType Algoritmo a ser utilizado para sugestão
     */
    @Transactional
    public void generateSuggestionsForIncident(UUID incidentId, AlgorithmType algorithmType) {
        IncidentEntity incidentEntity = findIncident(incidentId);

        // Remover sugestões anteriores deste algoritmo para o incidente
        // SOMENTE se não houver decisões associadas (evita race condition com accept)
        List<AllocationSuggestionEntity> oldSuggestions = suggestionRepository.findByIncidentIdAndAlgorithm(incidentId, algorithmType);
        List<AllocationSuggestionEntity> deletable = oldSuggestions.stream()
                .filter(s -> decisionRepository.findBySuggestionId(s.getId()).isEmpty())
                .toList();
        suggestionRepository.deleteAll(deletable);

        // 1. Buscar recursos disponíveis
        List<ResourceEntity> availableResources = resourceRepository.findAll().stream()
            .filter(ResourceEntity::isAvailable)
            .toList();

        // 2. Converter ResourceEntity → core Resource (com localização)
        List<Resource> coreResources = new ArrayList<>();
        for (ResourceEntity entity : availableResources) {
            org.locationtech.jts.geom.Point jtsPoint = entity.getLocation();
            com.suzano.core.geo.GeoPoint geoPoint = jtsPoint != null
                ? new com.suzano.core.geo.GeoPoint(jtsPoint.getY(), jtsPoint.getX())
                : null;

            Resource coreResource = new Resource(entity.getId().toString(), entity.getType());
            coreResource.setLocation(geoPoint);
            coreResources.add(coreResource);
        }

        // 3. Converter IncidentEntity → core Incident (com localização real)
        com.suzano.core.domain.organization.Farm fakeFarm = new com.suzano.core.domain.organization.Farm(1, "FAKE");
        org.locationtech.jts.geom.Point jtsIncidentPoint = incidentEntity.getLocation();
        com.suzano.core.geo.GeoPoint incidentGeoPoint = new com.suzano.core.geo.GeoPoint(
            jtsIncidentPoint.getY(),  // Y=lat
            jtsIncidentPoint.getX()   // X=lon
        );
        Incident coreIncident = new Incident(
            1,
            fakeFarm,
            incidentGeoPoint,
            com.suzano.core.enums.IncidentStatus.IN_PROGRESS,
            incidentEntity.getLevel() != null ? incidentEntity.getLevel() : 1,
            incidentEntity.getRiskFactor() != null ? incidentEntity.getRiskFactor() : 0.0
        );
        List<Incident> incidents = List.of(coreIncident);

        // 4. Buscar demanda por tipo de recurso para o nível do incidente
        List<DemandByLevelDTO> demandsForLevel = demandByLevelService.getDemandsByLevel(incidentEntity.getLevel());

        // 5. Selecionar algoritmo
        SolverType solverType = switch (algorithmType) {
            case NETWORK_SIMPLEX -> SolverType.NETWORK_SIMPLEX;
            case SUCCESSIVE_SHORTEST_PATH -> SolverType.SSP;
            case OR_TOOLS -> SolverType.OR_TOOLS;
        };

        // 6. Para cada tipo de recurso com demanda > 0, executar o algoritmo separadamente
        for (ResourceType resourceType : ResourceType.values()) {
            int demandForType = demandsForLevel.stream()
                    .filter(d -> d.resourceType() == resourceType)
                    .mapToInt(DemandByLevelDTO::quantity)
                    .findFirst()
                    .orElse(0);

            if (demandForType <= 0) {
                continue; // Pular tipos sem demanda
            }

            // 6.1 Filtrar recursos deste tipo
            List<Resource> resourcesOfType = coreResources.stream()
                    .filter(r -> r.getType() == resourceType)
                    .toList();

            if (resourcesOfType.isEmpty()) {
                continue; // Pular se não há recursos disponíveis deste tipo
            }

            // 6.2 Clusterizar apenas recursos deste tipo
            ResourceCluster clusterer = new ProximityResourceCluster();
            List<DynamicResourceCluster> clustersOfType = clusterer.cluster(resourcesOfType);

            if (clustersOfType.isEmpty()) {
                continue;
            }

            // 6.3 Construir grafo para este tipo
            Graph graph = new Graph(clustersOfType, incidents);

            // 6.4 Buscar pesos α (distance) e β (severity) da configuração
            Map<String, Double> weights = algorithmConfigurationService.getConfiguration().weights();
            double alpha = weights != null && weights.containsKey("distance") ? weights.get("distance") : 1.0;
            double beta = weights != null && weights.containsKey("severity") ? weights.get("severity") : 1.0;

            // 6.5 Calcular tempos de resposta brutos para normalização min-max
            double tMin = Double.MAX_VALUE;
            double tMax = Double.MIN_VALUE;
            double[][] rawTimes = new double[clustersOfType.size()][incidents.size()];
            for (int ci = 0; ci < clustersOfType.size(); ci++) {
                for (int ii = 0; ii < incidents.size(); ii++) {
                    double t = clustersOfType.get(ci).estimateResponseTimeMinutes(incidents.get(ii).getCenterLocation());
                    rawTimes[ci][ii] = t;
                    if (t < tMin) tMin = t;
                    if (t > tMax) tMax = t;
                }
            }
            double tRange = tMax - tMin;

            // 6.6 Supply dos clusters + arcos com custo: c = α·T̂ + β·(1 - R̂)
            double rNorm = Math.min(coreIncident.getRiskFactor() / 5.0, 1.0);
            int totalAvailableSupply = 0;
            for (int ci = 0; ci < clustersOfType.size(); ci++) {
                DynamicResourceCluster cluster = clustersOfType.get(ci);
                int count = cluster.getResourceCount();
                graph.setSupply(cluster, count);
                totalAvailableSupply += count;
                for (int ii = 0; ii < incidents.size(); ii++) {
                    double tNorm = tRange > 0 ? (rawTimes[ci][ii] - tMin) / tRange : 0.0;
                    double cost = alpha * tNorm + beta * (1.0 - rNorm);
                    graph.addArc(cluster, incidents.get(ii), cost, count);
                }
            }

            // 6.7 Demanda do incidente para este tipo (limitada pelo supply disponível)
            int actualDemand = Math.min(demandForType, totalAvailableSupply);
            for (Incident inc : incidents) {
                graph.setDemand(inc, actualDemand);
            }

            // 6.8 Executar solver
            MinCostFlowSolver solver = MinCostFlowSolverFactory.create(solverType);
            FlowSolution solution = solver.solve(graph);

            // 6.9 Persistir sugestões de alocação para este tipo
            for (FlowAssignment assignment : solution.assignments()) {
                if (assignment.flow() > 0) {
                    AllocationSuggestionEntity suggestion = new AllocationSuggestionEntity();
                    suggestion.setIncident(incidentEntity);
                    suggestion.setResourceType(resourceType);
                    suggestion.setSuggestedQuantity(assignment.flow());
                    suggestion.setAlgorithm(algorithmType);
                    suggestion.setUnitCost(assignment.unitCost());
                    suggestion.setTotalCost(assignment.cost());
                    suggestion.setCreatedAt(Instant.now());
                    suggestionRepository.save(suggestion);
                }
            }
        }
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
        org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AllocationService.class);
        try {
            IncidentEntity incident = findIncident(incidentId);
            AllocationSuggestionEntity suggestion = suggestionRepository.findById(suggestionId)
                    .orElseThrow(() -> NotFoundException.forEntity("Sugestao de alocacao", suggestionId));

            if (!suggestion.getIncident().getId().equals(incidentId)) {
                throw new IllegalArgumentException("A sugestao informada nao pertence ao incidente");
            }

            log.info("Aceitando sugestao {} tipo={} qtd={} para incidente {}",
                    suggestionId, suggestion.getResourceType(), suggestion.getSuggestedQuantity(), incidentId);

            List<ResourceEntity> availableResources = resourceRepository.findByType(suggestion.getResourceType()).stream()
                    .filter(ResourceEntity::isAvailable)
                    .sorted(Comparator.comparingDouble(resource -> distance(resource.getLocation(), incident.getLocation())))
                    .toList();

            log.info("Recursos disponiveis do tipo {}: {}", suggestion.getResourceType(), availableResources.size());

            int requiredQuantity = suggestion.getSuggestedQuantity();
            int toAllocate = Math.min(requiredQuantity, availableResources.size());

            List<ResourceEntity> selectedResources = availableResources.stream()
                    .limit(toAllocate)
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
                decision.setDecidedAt(now);
                decision.setDecidedBy(decidedBy);

                decisions.add(decision);
            }

            resourceRepository.saveAll(selectedResources);
            List<AllocationDecisionEntity> savedDecisions = decisionRepository.saveAll(decisions);

            log.info("Alocacao concluida: {} decisoes criadas", savedDecisions.size());

            // Transition status to IN_PROGRESS after allocation
            if (incident.getStatus() == IncidentStatus.WAITING_OPERATOR) {
                incidentService.updateStatus(incidentId, IncidentStatus.IN_PROGRESS);
                log.info("Status do incidente {} atualizado para IN_PROGRESS", incidentId);
            }

            return savedDecisions.stream()
                    .map(AllocationDecisionDTO::from)
                    .toList();
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(AllocationService.class)
                    .error("ERRO em acceptSuggestion incidentId={} suggestionId={}: {} - {}",
                            incidentId, suggestionId, e.getClass().getSimpleName(), e.getMessage(), e);
            throw e;
        }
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

        // Apaga sugestões antigas do incidente que não têm decisões associadas
        List<AllocationSuggestionEntity> oldSuggestions = suggestionRepository.findByIncidentId(incidentId);
        List<AllocationSuggestionEntity> deletable = oldSuggestions.stream()
                .filter(s -> decisionRepository.findBySuggestionId(s.getId()).isEmpty())
                .toList();
        suggestionRepository.deleteAll(deletable);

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
                decision.setDecidedAt(now);
                decision.setDecidedBy(decidedBy);

                decisions.add(decision);
            }

            resourceRepository.saveAll(selectedResources);
        }

        List<AllocationDecisionEntity> savedDecisions = decisionRepository.saveAll(decisions);

        // Transition status to IN_PROGRESS after manual allocation
        if (incident.getStatus() == IncidentStatus.WAITING_OPERATOR && !savedDecisions.isEmpty()) {
            incidentService.updateStatus(incidentId, IncidentStatus.IN_PROGRESS);
        }

        return savedDecisions.stream()
                .map(AllocationDecisionDTO::from)
                .toList();
    }

    private IncidentEntity findIncident(UUID incidentId) {
        return incidentRepository.findById(incidentId)
                .orElseThrow(() -> NotFoundException.forEntity("Incidente", incidentId));
    }

    /**
     * Aceita TODAS as sugestões de alocação de um incidente de uma vez.
     * Para cada sugestão, aloca os recursos do tipo correspondente.
     *
     * @param incidentId UUID do incidente
     * @param decidedById UUID do usuário que está aceitando
     * @return lista de todas as decisões criadas
     * @throws NotFoundException se incidente não existir
     */
    @Transactional
    public List<AllocationDecisionDTO> acceptAllSuggestions(UUID incidentId, UUID decidedById) {
        org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AllocationService.class);

        IncidentEntity incident = findIncident(incidentId);
        List<AllocationSuggestionEntity> suggestions = suggestionRepository.findByIncidentIdOrderByCreatedAtDesc(incidentId);

        if (suggestions.isEmpty()) {
            throw new IllegalStateException("Nenhuma sugestão encontrada para o incidente");
        }

        log.info("Aceitando {} sugestões para incidente {}", suggestions.size(), incidentId);

        // Agregar sugestões por tipo de recurso (pode haver múltiplas sugestões do mesmo tipo)
        Map<ResourceType, Integer> quantityByType = new LinkedHashMap<>();
        Map<ResourceType, AllocationSuggestionEntity> suggestionByType = new LinkedHashMap<>();

        for (AllocationSuggestionEntity suggestion : suggestions) {
            ResourceType type = suggestion.getResourceType();
            quantityByType.merge(type, suggestion.getSuggestedQuantity(), Integer::sum);
            // Mantém a primeira sugestão de cada tipo para vincular as decisões
            suggestionByType.putIfAbsent(type, suggestion);
        }

        List<AllocationDecisionEntity> allDecisions = new ArrayList<>();
        Instant now = Instant.now();

        com.suzano.backend.auth.entity.UserEntity decidedBy = userRepository.findById(decidedById)
                .orElseThrow(() -> NotFoundException.forEntity("Usuario", decidedById));

        for (Map.Entry<ResourceType, Integer> entry : quantityByType.entrySet()) {
            ResourceType resourceType = entry.getKey();
            int requiredQuantity = entry.getValue();
            AllocationSuggestionEntity suggestion = suggestionByType.get(resourceType);

            List<ResourceEntity> availableResources = resourceRepository.findByType(resourceType).stream()
                    .filter(ResourceEntity::isAvailable)
                    .sorted(Comparator.comparingDouble(resource -> distance(resource.getLocation(), incident.getLocation())))
                    .toList();

            int toAllocate = Math.min(requiredQuantity, availableResources.size());
            log.info("Tipo {}: requerido={}, disponível={}, alocando={}",
                    resourceType, requiredQuantity, availableResources.size(), toAllocate);

            List<ResourceEntity> selectedResources = availableResources.stream()
                    .limit(toAllocate)
                    .toList();

            for (ResourceEntity resource : selectedResources) {
                resource.assignToIncident(incidentId);

                AllocationDecisionEntity decision = new AllocationDecisionEntity();
                decision.setSuggestion(suggestion);
                decision.setIncident(incident);
                decision.setResource(resource);
                decision.setOrigin(AllocationOrigin.ALGORITHM);
                decision.setDecidedAt(now);
                decision.setDecidedBy(decidedBy);

                allDecisions.add(decision);
            }

            resourceRepository.saveAll(selectedResources);
        }

        List<AllocationDecisionEntity> savedDecisions = decisionRepository.saveAll(allDecisions);

        log.info("Alocação total concluída: {} decisões criadas", savedDecisions.size());

        // Transition status to IN_PROGRESS after allocation
        if (incident.getStatus() == IncidentStatus.WAITING_OPERATOR && !savedDecisions.isEmpty()) {
            incidentService.updateStatus(incidentId, IncidentStatus.IN_PROGRESS);
            log.info("Status do incidente {} atualizado para IN_PROGRESS", incidentId);
        }

        return savedDecisions.stream()
                .map(AllocationDecisionDTO::from)
                .toList();
    }

    /**
     * Libera todos os recursos alocados a um incidente.
     * Define o status dos recursos para AVAILABLE e limpa assignedIncidentId.
     *
     * @param incidentId UUID do incidente
     * @return quantidade de recursos liberados
     */
    @Transactional
    public int releaseResourcesForIncident(UUID incidentId) {
        List<AllocationDecisionEntity> decisions = decisionRepository.findByIncidentId(incidentId);

        if (decisions.isEmpty()) {
            return 0;
        }

        List<ResourceEntity> resourcesToRelease = decisions.stream()
                .map(AllocationDecisionEntity::getResource)
                .filter(resource -> resource.getAssignedIncidentId() != null
                        && resource.getAssignedIncidentId().equals(incidentId))
                .toList();

        for (ResourceEntity resource : resourcesToRelease) {
            resource.unassignFromIncident();
        }

        resourceRepository.saveAll(resourcesToRelease);

        return resourcesToRelease.size();
    }

    private double distance(Point resourceLocation, Point incidentLocation) {
        if (resourceLocation == null || incidentLocation == null) {
            return Double.MAX_VALUE;
        }
        return resourceLocation.distance(incidentLocation);
    }
}
