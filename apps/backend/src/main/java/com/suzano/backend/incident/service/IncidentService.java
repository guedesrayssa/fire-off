package com.suzano.backend.incident.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.suzano.backend.incident.dto.CreateIncidentRequestDTO;
import com.suzano.backend.incident.dto.IncidentResponseDTO;
import com.suzano.backend.incident.dto.UpdateIncidentRequestDTO;
import com.suzano.backend.incident.entity.IncidentEntity;
import com.suzano.backend.incident.entity.ReportEntity;
import com.suzano.backend.incident.entity.SimulacaoProductiveUnitEntity;
import com.suzano.backend.incident.event.IncidentCreatedEvent;
import com.suzano.backend.incident.event.IncidentSolvedEvent;
import com.suzano.backend.incident.repository.IncidentRepository;
import com.suzano.backend.incident.repository.ReportRepository;
import com.suzano.backend.risk.RiskService;
import com.suzano.backend.allocation.service.AllocationService;
import com.suzano.backend.shared.exception.NotFoundException;
import com.suzano.backend.shared.geo.GeoPointConverter;
import com.suzano.core.geo.GeoUtils;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.backend.allocation.repository.AllocationDecisionRepository;
import com.suzano.backend.allocation.repository.AllocationSuggestionRepository;
import com.suzano.core.enums.ResourceType;
import jakarta.persistence.EntityManager;
import org.locationtech.jts.geom.Point;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Service para operacoes de negocio relacionadas a incidentes.
 * <p>
 * Responsavel por:
 * <ul>
 *   <li>Criar novos incidentes a partir de requests da API</li>
 *   <li>Buscar incidentes por diversos criterios</li>
 *   <li>Gerenciar transicoes de status</li>
 *   <li>Converter entre Entity e DTO</li>
 * </ul>
 * <p>
 * Todas as operacoes de escrita sao transacionais.
 *
 * @see IncidentRepository
 * @see IncidentEntity
 */
@Service
public class IncidentService {

    private static final TypeReference<List<IncidentResponseDTO.StatusHistoryEntry>> STATUS_HISTORY_TYPE = new TypeReference<>() {
    };

    private final IncidentRepository repository;
    private final ReportRepository reportRepository;
    private final EntityManager entityManager;
    private final ObjectMapper objectMapper;
    private final RiskService riskService;
    private final ApplicationEventPublisher eventPublisher;
    private final AllocationDecisionRepository allocationDecisionRepository;
    private final AllocationSuggestionRepository allocationSuggestionRepository;

    /**
     * Construtor com injecao de dependencias.
     *
     * @param repository       repositorio JPA de incidentes
     * @param reportRepository repositorio JPA de reportes
     * @param riskService      servico de calculo de risco
     * @param eventPublisher   publicador de eventos Spring
     * @param allocationService servico de alocacao
     */
    public IncidentService(
            IncidentRepository repository,
            ReportRepository reportRepository,
            EntityManager entityManager,
            ObjectMapper objectMapper,
            RiskService riskService,
            ApplicationEventPublisher eventPublisher,
            AllocationDecisionRepository allocationDecisionRepository,
            AllocationSuggestionRepository allocationSuggestionRepository
    ) {
        this.repository = repository;
        this.reportRepository = reportRepository;
        this.entityManager = entityManager;
        this.objectMapper = objectMapper;
        this.riskService = riskService;
        this.eventPublisher = eventPublisher;
        this.allocationDecisionRepository = allocationDecisionRepository;
        this.allocationSuggestionRepository = allocationSuggestionRepository;
    }

    /**
     * Retorna todos os incidentes cadastrados.
     *
     * @return lista de DTOs de resposta
     */
    @Transactional
    public List<IncidentResponseDTO> findAll() {
        return repository.findAll().stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    /**
     * Busca incidente por ID.
     *
     * @param id UUID do incidente
     * @return DTO de resposta
     * @throws NotFoundException se o incidente nao existir
     */
    @Transactional
    public IncidentResponseDTO findById(UUID id) {
        IncidentEntity entity = repository.findById(id)
                .orElseThrow(() -> NotFoundException.forEntity("Incidente", id));
        return convertToResponseDTO(entity);
    }

    /**
     * Busca incidentes por status.
     *
     * @param status status desejado
     * @return lista de incidentes com o status especificado
     */
    @Transactional
    public List<IncidentResponseDTO> findByStatus(IncidentStatus status) {
        return repository.findByStatus(status).stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    /**
     * Busca todos os incidentes ativos ordenados por risco.
     * <p>
     * Considera ativos: OPEN, WAITING_OPERATOR, IN_PROGRESS.
     *
     * @return lista de incidentes ativos, do mais critico para o menos critico
     */
    @Transactional
    public List<IncidentResponseDTO> findAllActive() {
        return repository.findAllActiveOrderByRisk().stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    /**
     * Busca incidentes dentro de um raio a partir de um ponto.
     *
     * @param latitude     latitude do ponto central
     * @param longitude    longitude do ponto central
     * @param radiusMeters raio de busca em metros
     * @param status   lista opcional de status aceitos (se vier vazio não filtra por status)
     * @return lista de incidentes dentro do raio
     */
    @Transactional(readOnly = true)
    public List<IncidentResponseDTO> findWithinRadius(
            double latitude,
            double longitude,
            double radiusMeters,
            boolean filterByStatus,
            List<IncidentStatus> status
    ) {
        if (filterByStatus && (status == null || status.isEmpty())) {
            throw new IllegalArgumentException("Ao filtrar por status, informe ao menos um status");
        }

        List<IncidentStatus> normalizedStatus = status == null ? List.of() : status.stream()
                .distinct()
                .toList();

        return repository.findAll().stream()
                .filter(incident -> incident.getLocation() != null)
                .filter(incident -> GeoUtils.haversine(
                        latitude,
                        longitude,
                        incident.getLocation().getY(),
                        incident.getLocation().getX()
                ) * 1000 <= radiusMeters)
                .filter(incident -> !filterByStatus || normalizedStatus.contains(incident.getStatus()))
                .sorted(Comparator.comparing(IncidentEntity::getRiskFactor, Comparator.nullsLast(Double::compareTo)).reversed())
                .map(IncidentResponseDTO::from)
                .toList();
    }

    /**
     * Cria um novo incidente com seus reportes.
     * <p>
     * Converte latitude/longitude do DTO para Point do PostGIS.
     * O incidente e criado com valores default de risco e um evento e publicado
     * para calculo assincrono do risco baseado em dados meteorologicos.
     *
     * @param request   DTO com dados do incidente
     * @param createdBy UUID do usuario que esta criando
     * @return DTO de resposta com o incidente criado
     */
    @Transactional
    public IncidentResponseDTO create(CreateIncidentRequestDTO request, UUID createdBy) {
        Point location = GeoPointConverter.createPoint(request.latitude(), request.longitude());

        // Criar incidente com valores default (risco sera calculado async)
        IncidentEntity incident = new IncidentEntity(
                location,
                request.confirmed(),
                createdBy
        );

        incident.setProductiveUnit(findClosestProductiveUnit(request.latitude(), request.longitude()));

        incident.setStatusHistory(serializeStatusHistory(List.of(
                new IncidentResponseDTO.StatusHistoryEntry(null, incident.getStatus(), incident.getCreatedAt())
        )));

        incident = repository.save(incident);

        // Criar reporte associado ao incidente
        ReportEntity report = new ReportEntity(incident, request.sources(), location);
        reportRepository.save(report);

        // Publicar evento para calculo assincrono do risco
        eventPublisher.publishEvent(new IncidentCreatedEvent(
                incident.getId(),
                request.latitude(),
                request.longitude()
        ));

        return convertToResponseDTO(incident);
    }

    @Transactional
    public IncidentResponseDTO update(UUID id, UpdateIncidentRequestDTO request) {
        IncidentEntity entity = findIncident(id);

        entity.setLocation(GeoPointConverter.createPoint(request.latitude(), request.longitude()));
        entity.setLevel(request.level());
        entity.setConfirmed(request.confirmed());
        entity.setEstimatedAreaHectares(request.estimatedAreaHectares());
        entity.setProductiveUnit(resolveProductiveUnit(request.productiveUnitId()));

        entity = repository.save(entity);
        return convertToResponseDTO(entity);
    }

    /**
     * Recalcula o risco de um incidente baseado em dados meteorologicos atuais.
     * <p>
     * Util para atualizar o risco quando as condicoes meteorologicas mudam.
     *
     * @param id UUID do incidente
     * @return DTO de resposta atualizado com novo risco
     * @throws NotFoundException se o incidente nao existir
     */
    @Transactional
    public IncidentResponseDTO recalculateRisk(UUID id) {
        IncidentEntity entity = findIncident(id);

        double latitude = entity.getLocation().getY();
        double longitude = entity.getLocation().getX();

        RiskService.RiskResult risk = riskService.calculateRisk(latitude, longitude);

        entity.setRiskFactor(risk.fwi());
        entity.setLevel(risk.level());

        entity = repository.save(entity);
        return convertToResponseDTO(entity);
    }

    /**
     * Confirma um incidente (verificado em campo).
     *
     * @param id        UUID do incidente
     * @param confirmedBy UUID do usuario que esta confirmando
     * @return DTO de resposta atualizado
     * @throws NotFoundException se o incidente nao existir
     */
    @Transactional
    public IncidentResponseDTO confirm(UUID id, UUID confirmedBy) {
        IncidentEntity entity = findIncident(id);

        entity.setConfirmed(true);

        if (entity.getStatus() == IncidentStatus.OPEN ||
            entity.getStatus() == IncidentStatus.WAITING_OPERATOR) {
            return updateStatus(entity, IncidentStatus.IN_PROGRESS);
        }

        entity = repository.save(entity);
        return convertToResponseDTO(entity);
    }

    /**
     * Avanca o status do incidente para o proximo estado.
     * <p>
     * Sequencia: OPEN -> WAITING_OPERATOR -> IN_PROGRESS -> SOLVED
     *
     * @param id UUID do incidente
     * @return DTO de resposta atualizado
     * @throws NotFoundException     se o incidente nao existir
     * @throws IllegalStateException se o incidente ja estiver resolvido
     */
    @Transactional
    public IncidentResponseDTO advanceStatus(UUID id) {
        IncidentEntity entity = findIncident(id);
        return updateStatus(entity, entity.getStatus().next());
    }

    @Transactional
    public IncidentResponseDTO updateStatus(UUID id, IncidentStatus newStatus) {
        IncidentEntity entity = findIncident(id);
        return updateStatus(entity, newStatus);
    }

    /**
     * Marca o incidente como resolvido diretamente.
     *
     * @param id       UUID do incidente
     * @param solvedBy UUID do usuario que esta resolvendo
     * @return DTO de resposta atualizado
     * @throws NotFoundException     se o incidente nao existir
     * @throws IllegalStateException se o incidente ja estiver resolvido
     */
    @Transactional
    public IncidentResponseDTO solve(UUID id, UUID solvedBy) {
        return updateStatus(id, IncidentStatus.SOLVED);
    }

    /**
     * Remove um incidente.
     * <p>
     * Cuidado: esta operacao e irreversivel.
     *
     * @param id UUID do incidente
     * @throws NotFoundException se o incidente nao existir
     */
    @Transactional
    public void delete(UUID id) {
        IncidentEntity entity = findIncident(id);

        repository.delete(entity);
    }

    private IncidentEntity findIncident(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> NotFoundException.forEntity("Incidente", id));
    }

    private SimulacaoProductiveUnitEntity resolveProductiveUnit(UUID productiveUnitId) {
        if (productiveUnitId == null) {
            return null;
        }

        SimulacaoProductiveUnitEntity productiveUnit =
                entityManager.find(SimulacaoProductiveUnitEntity.class, productiveUnitId);

        if (productiveUnit == null) {
            throw NotFoundException.forEntity("Unidade produtiva", productiveUnitId);
        }

        return productiveUnit;
    }

    private IncidentResponseDTO updateStatus(IncidentEntity entity, IncidentStatus newStatus) {
        if (entity.getStatus() == newStatus) {
            throw new IllegalStateException("Incidente ja esta com status " + newStatus);
        }

        IncidentStatus previousStatus = entity.getStatus();
        entity.setStatus(newStatus);

        if (newStatus == IncidentStatus.SOLVED) {
            entity.setSolvedAt(Instant.now());
        } else {
            entity.setSolvedAt(null);
        }

        List<IncidentResponseDTO.StatusHistoryEntry> history = new ArrayList<>(readStatusHistory(entity.getStatusHistory()));
        history.add(new IncidentResponseDTO.StatusHistoryEntry(previousStatus, newStatus, Instant.now()));
        entity.setStatusHistory(serializeStatusHistory(history));

        entity = repository.save(entity);

        // Publicar evento para liberar recursos quando incidente for resolvido
        if (newStatus == IncidentStatus.SOLVED) {
            eventPublisher.publishEvent(new IncidentSolvedEvent(entity.getId()));
        }

        return convertToResponseDTO(entity);
    }

    private List<IncidentResponseDTO.StatusHistoryEntry> readStatusHistory(String statusHistory) {
        if (statusHistory == null || statusHistory.isBlank()) {
            return List.of();
        }

        try {
            return objectMapper.readValue(statusHistory, STATUS_HISTORY_TYPE);
        } catch (Exception ex) {
            throw new IllegalStateException("Nao foi possivel ler statusHistory do incidente", ex);
        }
    }

    private String serializeStatusHistory(List<IncidentResponseDTO.StatusHistoryEntry> history) {
        try {
            return objectMapper.writeValueAsString(history);
        } catch (Exception ex) {
            throw new IllegalStateException("Nao foi possivel serializar statusHistory do incidente", ex);
        }
    }

    private String calculateDemandSummary(Integer level) {
        if (level == null) return "Sem demanda definida";
        return switch (level) {
            case 1 -> "1 Brigada";
            case 2 -> "1 Brigada, 1 Veículo";
            case 3 -> "2 Brigadas, 1 Veículo";
            case 4 -> "3 Brigadas, 2 Veículos";
            case 5 -> "4 Brigadas, 2 Veículos";
            default -> level > 5 ? "Demanda crítica (5+)" : "1 Brigada";
        };
    }

    private IncidentResponseDTO convertToResponseDTO(IncidentEntity entity) {
        try {
            // Correção rápida: se ainda não tem unidade, mostra a mais próxima por conveniência (transiente)
            SimulacaoProductiveUnitEntity productiveUnit = entity.getProductiveUnit();
            if (productiveUnit == null && entity.getLocation() != null) {
                productiveUnit = findClosestProductiveUnit(
                    entity.getLocation().getY(), 
                    entity.getLocation().getX()
                );
            }

            String demandSummary = calculateDemandSummary(entity.getLevel());
            int allocatedCount = (int) allocationDecisionRepository.countByIncidentId(entity.getId());
            
            return new IncidentResponseDTO(
                    entity.getId(),
                    entity.getLocation() != null ? entity.getLocation().getY() : null,
                    entity.getLocation() != null ? entity.getLocation().getX() : null,
                    entity.getRiskFactor(),
                    entity.getLevel(),
                    entity.getStatus(),
                    entity.getStatus() != null ? entity.getStatus().getDisplayName() : "N/D",
                    entity.getConfirmed(),
                    entity.getEstimatedAreaHectares(),
                    IncidentResponseDTO.ProductiveUnitView.from(productiveUnit),
                    entity.getCreatedBy(),
                    entity.getCreatedAt(),
                    entity.getSolvedAt(),
                    IncidentResponseDTO.parseStatusHistory(entity.getStatusHistory()),
                    demandSummary,
                    allocatedCount
            );
        } catch (Exception e) {
            return IncidentResponseDTO.from(entity);
        }
    }

    private SimulacaoProductiveUnitEntity findClosestProductiveUnit(double latitude, double longitude) {
        try {
            var query = entityManager.createNativeQuery(
                "SELECT id FROM productive_units " +
                "ORDER BY location <-> ST_SetSRID(ST_MakePoint(:lon, :lat), 4326) " +
                "LIMIT 1");
            if (query == null) {
                return null;
            }

            List<?> result = query
                    .setParameter("lon", longitude)
                    .setParameter("lat", latitude)
                    .getResultList();
            
            if (result == null || result.isEmpty()) return null;
            
            Object idObj = result.get(0);
            UUID unitId = null;
            if (idObj instanceof UUID) {
                unitId = (UUID) idObj;
            } else if (idObj instanceof String) {
                unitId = UUID.fromString((String) idObj);
            }
            
            return (unitId != null) ? entityManager.find(SimulacaoProductiveUnitEntity.class, unitId) : null;
        } catch (Exception e) {
            return null;
        }
    }
}
