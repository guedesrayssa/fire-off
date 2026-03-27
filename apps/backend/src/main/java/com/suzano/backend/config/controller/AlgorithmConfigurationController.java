package com.suzano.backend.config.controller;

import com.suzano.backend.config.dto.AlgorithmConfigurationDTO;
import com.suzano.backend.config.service.AlgorithmConfigurationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/config/algorithm")
public class AlgorithmConfigurationController {

    private final AlgorithmConfigurationService service;

    public AlgorithmConfigurationController(AlgorithmConfigurationService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<AlgorithmConfigurationDTO> getConfiguration() {
        return ResponseEntity.ok(service.getConfiguration());
    }

    @PutMapping
    public ResponseEntity<AlgorithmConfigurationDTO> updateConfiguration(@Valid @RequestBody AlgorithmConfigurationDTO dto) {
        return ResponseEntity.ok(service.updateConfiguration(dto));
    }
}
