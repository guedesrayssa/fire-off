package com.suzano.backend.resource.service;

import com.suzano.backend.resource.dto.CreateResourceRequestDTO;
import com.suzano.backend.resource.dto.ResourceResponseDTO;
import com.suzano.backend.resource.dto.UpdateResourceStatusDTO;
import com.suzano.backend.resource.entity.ResourceEntity;
import com.suzano.backend.resource.repository.ResourceRepository;
import com.suzano.backend.shared.exception.NotFoundException;
import com.suzano.backend.shared.geo.GeoPointConverter;
import com.suzano.core.enums.OperationalStatus;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Service para operacoes de negocio relacionadas a recursos.
 * <p>
 * Responsavel por:
 * <ul>
 *   <li>Criar novos recursos a partir de requests da API</li>
 *   <li>Buscar recursos por diversos criterios</li>
 *   <li>Gerenciar transicoes de status com validacao de maquina de estados</li>
 *   <li>Converter entre Entity e DTO</li>
 * </ul>
 * <p>
 * Implementa maquina de estados para transicoes de status operacional.
 * Estados especiais (MAINTENANCE, OUT_OF_SERVICE) podem ser acessados de qualquer estado.
 * <p>
 * Todas as operacoes de escrita sao transacionais.
 *
 * @see ResourceRepository
 * @see ResourceEntity
 */
@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;

    /**
     * Mapa de transicoes validas da maquina de estados.
     * Chave: status atual, Valor: conjunto de proximos estados permitidos.
     */
    private static final Map<OperationalStatus, Set<OperationalStatus>> VALID_TRANSITIONS;

    /**
     * Estados especiais que podem ser acessados de qualquer estado.
     */
    private static final Set<OperationalStatus> SPECIAL_STATES = Set.of(
            OperationalStatus.MAINTENANCE,
            OperationalStatus.OUT_OF_SERVICE
    );

    static {
        Map<OperationalStatus, Set<OperationalStatus>> transitions = new EnumMap<>(OperationalStatus.class);

        // Ciclo normal de operacao
        transitions.put(OperationalStatus.AVAILABLE, Set.of(OperationalStatus.DISPATCHED));
        transitions.put(OperationalStatus.DISPATCHED, Set.of(OperationalStatus.ON_SITE));
        transitions.put(OperationalStatus.ON_SITE, Set.of(OperationalStatus.RETURNING));
        transitions.put(OperationalStatus.RETURNING, Set.of(OperationalStatus.AVAILABLE));

        // Estados especiais podem retornar para AVAILABLE
        transitions.put(OperationalStatus.MAINTENANCE, Set.of(OperationalStatus.AVAILABLE));
        transitions.put(OperationalStatus.OUT_OF_SERVICE, Set.of(OperationalStatus.AVAILABLE));

        VALID_TRANSITIONS = Collections.unmodifiableMap(transitions);
    }

    /**
     * Construtor com injecao de dependencias.
     *
     * @param resourceRepository repositorio JPA de recursos
     */
    public ResourceService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    /**
     * Retorna todos os recursos cadastrados.
     *
     * @return lista de DTOs de resposta
     */
    public List<ResourceResponseDTO> findAll() {
        return resourceRepository.findAll().stream()
                .map(ResourceResponseDTO::from)
                .toList();
    }

    /**
     * Busca recurso por ID.
     *
     * @param id UUID do recurso
     * @return DTO de resposta
     * @throws NotFoundException se o recurso nao existir
     */
    public ResourceResponseDTO findById(UUID id) {
        ResourceEntity entity = resourceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Resource not found with id: " + id));
        return ResourceResponseDTO.from(entity);
    }

    /**
     * Busca recursos por base de atuacao.
     *
     * @param baseStationId UUID da base de atuacao
     * @return lista de recursos da base
     */
    public List<ResourceResponseDTO> findByBaseStation(UUID baseStationId) {
        return resourceRepository.findByBaseStationId(baseStationId).stream()
                .map(ResourceResponseDTO::from)
                .toList();
    }

    /**
     * Busca todos os recursos disponiveis para alocacao.
     *
     * @return lista de recursos com status AVAILABLE
     */
    public List<ResourceResponseDTO> findAvailable() {
        return resourceRepository.findByStatus(OperationalStatus.AVAILABLE).stream()
                .map(ResourceResponseDTO::from)
                .toList();
    }

    /**
     * Cria um novo recurso.
     * <p>
     * Converte latitude/longitude do DTO para Point do PostGIS.
     * O recurso e criado com status AVAILABLE.
     *
     * @param request DTO com dados do recurso
     * @return DTO de resposta com o recurso criado
     */
    @Transactional
    public ResourceResponseDTO create(CreateResourceRequestDTO request) {
        Point location = GeoPointConverter.createPoint(request.latitude(), request.longitude());

        ResourceEntity entity = new ResourceEntity(
                request.name(),
                request.type(),
                location,
                request.baseStationId()
        );

        entity = resourceRepository.save(entity);

        return ResourceResponseDTO.from(entity);
    }

    /**
     * Atualiza o status operacional de um recurso.
     * <p>
     * Valida transicoes usando maquina de estados, exceto se force=true.
     * Estados especiais (MAINTENANCE, OUT_OF_SERVICE) sempre sao permitidos.
     *
     * @param id  UUID do recurso
     * @param dto DTO com novo status e flag force
     * @return DTO de resposta atualizado
     * @throws NotFoundException     se o recurso nao existir
     * @throws IllegalStateException se a transicao for invalida e force=false
     */
    @Transactional
    public ResourceResponseDTO updateStatus(UUID id, UpdateResourceStatusDTO dto) {
        ResourceEntity entity = resourceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Resource not found with id: " + id));

        OperationalStatus currentStatus = entity.getStatus();
        OperationalStatus newStatus = dto.status();
        boolean force = dto.force() != null && dto.force();

        // Se force=true, permite qualquer transicao
        if (!force) {
            validateTransition(currentStatus, newStatus);
        }

        entity.setStatus(newStatus);
        entity = resourceRepository.save(entity);

        return ResourceResponseDTO.from(entity);
    }

    /**
     * Valida se a transicao de status e permitida pela maquina de estados.
     * <p>
     * Estados especiais (MAINTENANCE, OUT_OF_SERVICE) sempre sao permitidos.
     *
     * @param from status atual
     * @param to   status desejado
     * @throws IllegalStateException se a transicao for invalida
     */
    private void validateTransition(OperationalStatus from, OperationalStatus to) {
        // Estados especiais podem ser acessados de qualquer estado
        if (SPECIAL_STATES.contains(to)) {
            return;
        }

        Set<OperationalStatus> allowedTransitions = VALID_TRANSITIONS.get(from);

        if (allowedTransitions == null || !allowedTransitions.contains(to)) {
            throw new IllegalStateException(
                    String.format("Invalid status transition from %s to %s", from, to)
            );
        }
    }
}
