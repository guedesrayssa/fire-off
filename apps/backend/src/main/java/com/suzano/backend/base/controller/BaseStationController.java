package com.suzano.backend.base.controller;

import com.suzano.backend.base.dto.BaseStationResponseDTO;
import com.suzano.backend.base.dto.CreateBaseStationRequestDTO;
import com.suzano.backend.base.service.BaseStationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bases")
public class BaseStationController {

    private final BaseStationService service;

    public BaseStationController(BaseStationService service) {
        this.service = service;
    }

    @GetMapping
    public List<BaseStationResponseDTO> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public BaseStationResponseDTO findById(@PathVariable("id") UUID id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BaseStationResponseDTO create(@Valid @RequestBody CreateBaseStationRequestDTO request) {
        return service.create(request);
    }
}
