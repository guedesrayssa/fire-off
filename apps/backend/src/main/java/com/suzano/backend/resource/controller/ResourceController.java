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

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceService service;

    public ResourceController(ResourceService service) {
        this.service = service;
    }

    @GetMapping
    public List<ResourceResponseDTO> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResourceResponseDTO findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @GetMapping("/base/{baseId}")
    public List<ResourceResponseDTO> findByBaseStation(@PathVariable UUID baseId) {
        return service.findByBaseStation(baseId);
    }

    @GetMapping("/available")
    public List<ResourceResponseDTO> findAvailable() {
        return service.findAvailable();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResourceResponseDTO create(@Valid @RequestBody CreateResourceRequestDTO request) {
        return service.create(request);
    }

    @PatchMapping("/{id}/status")
    public ResourceResponseDTO updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateResourceStatusDTO request) {
        return service.updateStatus(id, request);
    }
}
