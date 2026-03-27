package com.suzano.backend.allocation.controller;

import com.suzano.backend.allocation.dto.AcceptAllocationRequestDTO;
import com.suzano.backend.allocation.dto.AllocateManuallyRequestDTO;
import com.suzano.backend.allocation.dto.AllocationDecisionDTO;
import com.suzano.backend.allocation.dto.AllocationSuggestionDTO;
import com.suzano.backend.allocation.service.AllocationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller REST para operações de alocação de recursos a incidentes.
 * <p>
 * Endpoints:
 * <ul>
 *   <li>GET /api/incidents/{id}/suggestions</li>
 *   <li>POST /api/incidents/{id}/accept</li>
 *   <li>POST /api/incidents/{id}/allocate</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/incidents/{incidentId}")
public class AllocationController {

    private final AllocationService service;

    public AllocationController(AllocationService service) {
        this.service = service;
    }

    /**
     * Lista sugestões de alocação para o incidente.
     *
     * @param incidentId UUID do incidente
     * @return lista de sugestões
     */
    @GetMapping("/suggestions")
    public List<AllocationSuggestionDTO> listSuggestions(@PathVariable("incidentId") UUID incidentId) {
        return service.listSuggestions(incidentId);
    }

    /**
     * Gera (ou regenera) sugestões de alocação para o incidente sem recalcular o risco meteorológico.
     * Útil para incidentes já existentes que ainda não possuem sugestões.
     *
     * @param incidentId UUID do incidente
     * @return lista de sugestões geradas
     */
    @PostMapping("/suggestions/generate")
    public List<AllocationSuggestionDTO> generateSuggestions(@PathVariable("incidentId") UUID incidentId) {
        service.generateSuggestionsForIncident(incidentId);
        return service.listSuggestions(incidentId);
    }

    /**
     * Aceita uma sugestão de alocação e realiza o despacho automático.
     *
     * @param incidentId UUID do incidente
     * @param request DTO com o id da sugestão a ser aceita
     * @return lista de decisões de alocação criadas
     */
    @PostMapping("/accept")
    @ResponseStatus(HttpStatus.CREATED)
        public List<AllocationDecisionDTO> acceptSuggestion(
            @PathVariable("incidentId") UUID incidentId,
            @Valid @RequestBody AcceptAllocationRequestDTO request,
            @RequestHeader(value = "X-User-Id") UUID userId
    ) {
        return service.acceptSuggestion(incidentId, request.suggestionId(), userId);
    }

    /**
     * Aceita TODAS as sugestões de alocação de um incidente de uma vez.
     * Aloca recursos de todos os tipos conforme sugerido pelo algoritmo.
     *
     * @param incidentId UUID do incidente
     * @return lista de todas as decisões de alocação criadas
     */
    @PostMapping("/accept-all")
    @ResponseStatus(HttpStatus.CREATED)
    public List<AllocationDecisionDTO> acceptAllSuggestions(
            @PathVariable("incidentId") UUID incidentId,
            @RequestHeader(value = "X-User-Id") UUID userId
    ) {
        return service.acceptAllSuggestions(incidentId, userId);
    }

    /**
     * Realiza alocação manual de recursos para o incidente.
     *
     * @param incidentId UUID do incidente
     * @param request DTO com quantidades por tipo de recurso
     * @return lista de decisões de alocação criadas
     */
    @PostMapping("/allocate")
    @ResponseStatus(HttpStatus.CREATED)
    public List<AllocationDecisionDTO> allocateManually(
            @PathVariable("incidentId") UUID incidentId,
            @Valid @RequestBody AllocateManuallyRequestDTO request,
            @RequestHeader(value = "X-User-Id") UUID userId
    ) {
        return service.allocateManually(incidentId, request, userId);
    }
}
