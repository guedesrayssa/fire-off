package com.suzano.backend.productiveunit.controller;

import com.suzano.backend.productiveunit.dto.CreateProductiveUnitRequestDTO;
import com.suzano.backend.productiveunit.dto.ProductiveUnitResponseDTO;
import com.suzano.backend.productiveunit.service.ProductiveUnitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST controller para gerenciamento de unidades produtivas.
 *
 * <p>Expoe endpoints para CRUD de unidades produtivas (areas florestais)
 * onde incidentes podem ocorrer.</p>
 *
 * @see ProductiveUnitService
 */
@RestController
@RequestMapping("/api/productive-units")
public class ProductiveUnitController {

    private final ProductiveUnitService productiveUnitService;

    public ProductiveUnitController(ProductiveUnitService productiveUnitService) {
        this.productiveUnitService = productiveUnitService;
    }

    /**
     * Lista todas as unidades produtivas cadastradas.
     *
     * @return lista de unidades (pode ser vazia)
     */
    @GetMapping
    public List<ProductiveUnitResponseDTO> findAll() {
        return productiveUnitService.findAll();
    }

    /**
     * Busca uma unidade produtiva por ID.
     *
     * @param id identificador unico da unidade
     * @return dados da unidade encontrada
     */
    @GetMapping("/{id}")
    public ProductiveUnitResponseDTO findById(@PathVariable("id") UUID id) {
        return productiveUnitService.findById(id);
    }

    /**
     * Cria uma nova unidade produtiva.
     *
     * @param request dados da unidade a ser criada
     * @return dados da unidade criada com ID gerado
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductiveUnitResponseDTO create(@Valid @RequestBody CreateProductiveUnitRequestDTO request) {
        return productiveUnitService.create(request);
    }

    /**
     * Remove uma unidade produtiva.
     *
     * @param id identificador unico da unidade
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") UUID id) {
        productiveUnitService.delete(id);
    }
}
