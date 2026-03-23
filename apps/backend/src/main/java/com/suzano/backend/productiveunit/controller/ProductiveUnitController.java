package com.suzano.backend.productiveunit.controller;

import com.suzano.backend.productiveunit.dto.CreateProductiveUnitRequestDTO;
import com.suzano.backend.productiveunit.dto.ProductiveUnitResponseDTO;
import com.suzano.backend.productiveunit.service.ProductiveUnitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/productive-units")
public class ProductiveUnitController {

    private final ProductiveUnitService productiveUnitService;

    public ProductiveUnitController(ProductiveUnitService productiveUnitService) {
        this.productiveUnitService = productiveUnitService;
    }

    @GetMapping
    public List<ProductiveUnitResponseDTO> findAll() {
        return productiveUnitService.findAll();
    }

    @GetMapping("/{id}")
    public ProductiveUnitResponseDTO findById(@PathVariable UUID id) {
        return productiveUnitService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductiveUnitResponseDTO create(@Valid @RequestBody CreateProductiveUnitRequestDTO request) {
        return productiveUnitService.create(request);
    }
}
