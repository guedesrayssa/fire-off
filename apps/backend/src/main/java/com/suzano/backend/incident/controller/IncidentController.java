package com.suzano.backend.incident.controller;

import com.suzano.backend.incident.dto.CreateIncidentRequestDTO;
import com.suzano.backend.incident.dto.IncidentResponseDTO;
import com.suzano.backend.incident.dto.UpdateIncidentRequestDTO;
import com.suzano.backend.incident.service.IncidentService;
import com.suzano.core.enums.IncidentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller REST para gerenciamento de incidentes.
 * <p>
 * Endpoints disponiveis:
 * <ul>
 *   <li>GET /api/incidents - Listar todos</li>
 *   <li>GET /api/incidents/{id} - Buscar por ID</li>
 *   <li>GET /api/incidents/status/{status} - Filtrar por status</li>
 *   <li>GET /api/incidents/active - Listar ativos ordenados por risco</li>
 *   <li>POST /api/incidents - Criar novo (calcula risco automaticamente)</li>
 *   <li>PUT /api/incidents/{id} - Editar incidente</li>
 *   <li>PATCH /api/incidents/{id}/status - Atualizar status</li>
 *   <li>POST /api/incidents/{id}/confirm - Confirmar incidente</li>
 *   <li>POST /api/incidents/{id}/solve - Resolver incidente</li>
 *   <li>POST /api/incidents/{id}/recalculate-risk - Recalcular risco</li>
 *   <li>DELETE /api/incidents/{id} - Remover</li>
 * </ul>
 *
 * @see IncidentService
 */
@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService service;

    /**
     * Construtor com injecao de dependencias.
     *
     * @param service service de incidentes
     */
    public IncidentController(IncidentService service) {
        this.service = service;
    }

    /**
     * Lista todos os incidentes.
     *
     * @return lista de incidentes
     */
    @GetMapping
    public List<IncidentResponseDTO> findAll() {
        return service.findAll();
    }

    /**
     * Busca incidente por ID.
     *
     * @param id UUID do incidente
     * @return incidente encontrado
     */
    @GetMapping("/{id}")
    public IncidentResponseDTO findById(@PathVariable("id") UUID id) {
        return service.findById(id);
    }

    /**
     * Lista incidentes filtrados por status.
     *
     * @param status status desejado (OPEN, WAITING_OPERATOR, IN_PROGRESS, SOLVED)
     * @return lista de incidentes com o status
     */
    @GetMapping("/status/{status}")
    public List<IncidentResponseDTO> findByStatus(@PathVariable("status") IncidentStatus status) {
        return service.findByStatus(status);
    }

    /**
     * Lista incidentes ativos ordenados por risco decrescente.
     * <p>
     * Considera ativos: OPEN, WAITING_OPERATOR, IN_PROGRESS.
     *
     * @return lista de incidentes ativos
     */
    @GetMapping("/active")
    public List<IncidentResponseDTO> findAllActive() {
        return service.findAllActive();
    }

    /**
     * Busca incidentes dentro de um raio.
     *
     * @param latitude     latitude do ponto central
     * @param longitude    longitude do ponto central
     * @param status       lista opcional de status aceitos (se vier vazio não filtra por status)
     * @param radiusMeters raio de busca em metros (default 10000)
     * @return lista de incidentes dentro do raio
     */
    @GetMapping("/nearby")
    public List<IncidentResponseDTO> findNearby(
            @RequestParam("latitude") double latitude,
            @RequestParam("longitude") double longitude,
            @RequestParam(value = "status", required = false) List<IncidentStatus> status,
            @RequestParam("filterByStatus") boolean filterByStatus,
            @RequestParam(value = "radiusMeters", defaultValue = "10000") double radiusMeters) {
        return service.findWithinRadius(latitude, longitude, radiusMeters, filterByStatus, status);
    }

    /**
     * Cria um novo incidente.
     *
     * @param request DTO com dados do incidente
     * @param userId  UUID do usuário (via header X-User-Id)
     * @return incidente criado
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IncidentResponseDTO create(
            @Valid @RequestBody CreateIncidentRequestDTO request,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        return service.create(request, userId);
    }

    /**
     * Atualiza dados de um incidente.
     *
     * @param id      UUID do incidente
     * @param request dados a serem atualizados
     * @return incidente atualizado
     */
    @PutMapping("/{id}")
    public IncidentResponseDTO update(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateIncidentRequestDTO request) {
        return service.update(id, request);
    }

    /**
     * Atualiza o status de um incidente.
     * <p>
     * Adiciona entrada no historico de status.
     *
     * @param id      UUID do incidente
     * @param request novo status
     * @return incidente atualizado com historico
     */
    @PatchMapping("/{id}/status")
    public IncidentResponseDTO updateStatus(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateIncidentStatusRequest request) {
        return service.updateStatus(id, IncidentStatus.valueOf(request.status()));
    }

    /**
     * Confirma um incidente (verificado em campo).
     *
     * @param id     UUID do incidente
     * @param userId UUID do usuario (via header X-User-Id)
     * @return incidente atualizado
     */
    @PostMapping("/{id}/confirm")
    public IncidentResponseDTO confirm(
            @PathVariable("id") UUID id,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        return service.confirm(id, userId);
    }

    /**
     * Resolve um incidente.
     *
     * @param id     UUID do incidente
     * @param userId UUID do usuario (via header X-User-Id)
     * @return incidente atualizado
     */
    @PostMapping("/{id}/solve")
    public IncidentResponseDTO solve(
            @PathVariable("id") UUID id,
            @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
        return service.solve(id, userId);
    }

    /**
     * Recalcula o risco de um incidente com dados meteorologicos atuais.
     * <p>
     * Util para atualizar o risco quando as condicoes climaticas mudam.
     *
     * @param id UUID do incidente
     * @return incidente atualizado com novo risco
     */
    @PostMapping("/{id}/recalculate-risk")
    public IncidentResponseDTO recalculateRisk(@PathVariable("id") UUID id) {
        return service.recalculateRisk(id);
    }

    /**
     * Remove um incidente.
     *
     * @param id UUID do incidente
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") UUID id) {
        service.delete(id);
    }

    /**
     * DTO interno para requisicao de atualizacao de status.
     *
     * @param status novo status como string (sera convertido para enum)
     */
    private record UpdateIncidentStatusRequest(
            @NotNull(message = "Status e obrigatorio")
            String status
    ) {
    }
}
