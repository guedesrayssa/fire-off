package com.suzano.backend.baseStation.controller;

import com.suzano.backend.baseStation.dto.BaseStationResponseDTO;
import com.suzano.backend.baseStation.service.BaseStationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
