package com.suzano.backend.resource.controller;

import com.suzano.backend.resource.dto.CreateResourceRequestDTO;
import com.suzano.backend.resource.dto.ResourceResponseDTO;
import com.suzano.backend.resource.dto.UpdateResourceStatusDTO;
import com.suzano.backend.resource.service.ResourceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller para gerenciamento de recursos de combate a incendio.
 *
 * <p>Expoe endpoints para CRUD de recursos (brigadas, caminhoes, aeronaves)
 * e gerenciamento de status operacional.</p>
 *
 * @see ResourceService
 */
@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceService service;

    public ResourceController(ResourceService service) {
        this.service = service;
    }

    /**
     * Lista todos os recursos cadastrados.
     *
     * @return lista de recursos (pode ser vazia)
     */
    @GetMapping
    public List<ResourceResponseDTO> findAll() {
        return service.findAll();
    }

    /**
     * Busca um recurso por ID.
     *
     * @param id identificador unico do recurso
     * @return dados do recurso encontrado
     */
    @GetMapping("/{id}")
    public ResourceResponseDTO findById(@PathVariable("id") UUID id) {
        return service.findById(id);
    }

    /**
     * Lista recursos de uma base especifica.
     *
     * @param baseId identificador da base
     * @return recursos alocados na base
     */
    @GetMapping("/base/{baseId}")
    public List<ResourceResponseDTO> findByBaseStation(@PathVariable("baseId") UUID baseId) {
        return service.findByBaseStation(baseId);
    }

    /**
     * Lista apenas recursos disponiveis para despacho.
     *
     * @return recursos com status AVAILABLE
     */
    @GetMapping("/available")
    public List<ResourceResponseDTO> findAvailable() {
        return service.findAvailable();
    }

    /**
     * Cria um novo recurso.
     *
     * @param request dados do recurso a ser criado
     * @return dados do recurso criado com ID gerado
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResourceResponseDTO create(@Valid @RequestBody CreateResourceRequestDTO request) {
        return service.create(request);
    }

    /**
     * Atualiza o status operacional de um recurso.
     *
     * @param id identificador do recurso
     * @param request novo status (e flag force opcional)
     * @return recurso com status atualizado
     */
    @PatchMapping("/{id}/status")
    public ResourceResponseDTO updateStatus(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateResourceStatusDTO request) {
        return service.updateStatus(id, request);
    }
}
