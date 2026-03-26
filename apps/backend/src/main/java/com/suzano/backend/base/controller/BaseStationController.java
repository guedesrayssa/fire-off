package com.suzano.backend.base.controller;

import com.suzano.backend.base.dto.BaseStationResponseDTO;
import com.suzano.backend.base.dto.CreateBaseStationRequestDTO;
import com.suzano.backend.base.service.BaseStationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller para gerenciamento de bases de operacao.
 *
 * <p>Expoe endpoints para CRUD de bases onde recursos de combate
 * a incendio ficam alocados.</p>
 *
 * @see BaseStationService
 */
@RestController
@RequestMapping("/api/bases")
public class BaseStationController {

    private final BaseStationService service;

    public BaseStationController(BaseStationService service) {
        this.service = service;
    }

    /**
     * Lista todas as bases de operacao cadastradas.
     *
     * @return lista de bases (pode ser vazia)
     */
    @GetMapping
    public List<BaseStationResponseDTO> findAll() {
        return service.findAll();
    }

    /**
     * Busca uma base de operacao por ID.
     *
     * @param id identificador unico da base
     * @return dados da base encontrada
     */
    @GetMapping("/{id}")
    public BaseStationResponseDTO findById(@PathVariable("id") UUID id) {
        return service.findById(id);
    }

    /**
     * Cria uma nova base de operacao.
     *
     * @param request dados da base a ser criada
     * @return dados da base criada com ID gerado
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BaseStationResponseDTO create(@Valid @RequestBody CreateBaseStationRequestDTO request) {
        return service.create(request);
    }

    /**
     * Remove uma base de operacao.
     *
     * @param id identificador unico da base
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") UUID id) {
        service.delete(id);
    }
}
