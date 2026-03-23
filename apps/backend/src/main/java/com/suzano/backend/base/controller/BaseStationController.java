package com.suzano.backend.base.controller;

import com.suzano.backend.base.dto.BaseStationResponseDTO;
import com.suzano.backend.base.service.BaseStationService;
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
