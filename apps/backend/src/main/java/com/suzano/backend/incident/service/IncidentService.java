package com.suzano.backend.incident.service;

import com.suzano.backend.incident.dto.CreateIncidentRequestDTO;
import com.suzano.backend.incident.dto.IncidentResponseDTO;
import com.suzano.backend.incident.entity.IncidentEntity;
import com.suzano.backend.incident.repository.IncidentRepository;
import com.suzano.backend.shared.exception.NotFoundException;
import com.suzano.core.enums.IncidentStatus;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    private final IncidentRepository repository;

    /**
     * GeometryFactory para criar objetos Point do JTS/PostGIS.
     * SRID 4326 = WGS84 (sistema de coordenadas GPS padrao).
     */
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    /**
     * Construtor com injecao de dependencias.
     *
     * @param repository repositorio JPA de incidentes
     */
    public IncidentService(IncidentRepository repository) {
        this.repository = repository;
    }

    /**
     * Retorna todos os incidentes cadastrados.
     *
     * @return lista de DTOs de resposta
     */
    public List<IncidentResponseDTO> findAll() {
        return repository.findAll().stream()
                .map(IncidentResponseDTO::from)
                .toList();
    }

    /**
     * Busca incidente por ID.
     *
     * @param id UUID do incidente
     * @return DTO de resposta
     * @throws NotFoundException se o incidente nao existir
     */
    public IncidentResponseDTO findById(UUID id) {
        IncidentEntity entity = repository.findById(id)
                .orElseThrow(() -> NotFoundException.forEntity("Incidente", id));
        return IncidentResponseDTO.from(entity);
    }

    /**
     * Busca incidentes por status.
     *
     * @param status status desejado
     * @return lista de incidentes com o status especificado
     */
    public List<IncidentResponseDTO> findByStatus(IncidentStatus status) {
        return repository.findByStatus(status).stream()
                .map(IncidentResponseDTO::from)
                .toList();
    }

    /**
     * Busca todos os incidentes ativos ordenados por risco.
     * <p>
     * Considera ativos: OPEN, WAITING_OPERATOR, IN_PROGRESS.
     *
     * @return lista de incidentes ativos, do mais critico para o menos critico
     */
    public List<IncidentResponseDTO> findAllActive() {
        return repository.findAllActiveOrderByRisk().stream()
                .map(IncidentResponseDTO::from)
                .toList();
    }

    /**
     * Busca incidentes dentro de um raio a partir de um ponto.
     *
     * @param latitude     latitude do ponto central
     * @param longitude    longitude do ponto central
     * @param radiusMeters raio de busca em metros
     * @return lista de incidentes dentro do raio
     */
    public List<IncidentResponseDTO> findWithinRadius(double latitude, double longitude, double radiusMeters) {
        return repository.findWithinRadius(latitude, longitude, radiusMeters).stream()
                .map(IncidentResponseDTO::from)
                .toList();
    }

    /**
     * Cria um novo incidente.
     * <p>
     * Converte latitude/longitude do DTO para Point do PostGIS.
     * O incidente e criado com status OPEN.
     *
     * @param request   DTO com dados do incidente
     * @param createdBy UUID do usuario que esta criando
     * @return DTO de resposta com o incidente criado
     */
    @Transactional
    public IncidentResponseDTO create(CreateIncidentRequestDTO request, UUID createdBy) {
        // Criar Point do PostGIS a partir de lat/lng
        // Atencao: MakePoint recebe (X, Y) = (longitude, latitude)
        Point location = geometryFactory.createPoint(
                new Coordinate(request.longitude(), request.latitude())
        );

        IncidentEntity entity = new IncidentEntity(
                location,
                request.riskFactor(),
                request.level(),
                createdBy
        );

        entity = repository.save(entity);

        return IncidentResponseDTO.from(entity);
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
        IncidentEntity entity = repository.findById(id)
                .orElseThrow(() -> NotFoundException.forEntity("Incidente", id));

        entity.setConfirmed(true);
        entity = repository.save(entity);

        return IncidentResponseDTO.from(entity);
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
        IncidentEntity entity = repository.findById(id)
                .orElseThrow(() -> NotFoundException.forEntity("Incidente", id));

        IncidentStatus nextStatus = entity.getStatus().next();
        entity.setStatus(nextStatus);

        if (nextStatus == IncidentStatus.SOLVED) {
            entity.solve();
        }

        entity = repository.save(entity);

        return IncidentResponseDTO.from(entity);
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
        IncidentEntity entity = repository.findById(id)
                .orElseThrow(() -> NotFoundException.forEntity("Incidente", id));

        entity.solve();
        entity = repository.save(entity);

        return IncidentResponseDTO.from(entity);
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
        IncidentEntity entity = repository.findById(id)
                .orElseThrow(() -> NotFoundException.forEntity("Incidente", id));

        repository.delete(entity);
    }
}
