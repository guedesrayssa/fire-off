package com.suzano.backend.config.controller;

import com.suzano.backend.config.dto.DemandByLevelDTO;
import com.suzano.backend.config.dto.DemandByLevelRequestDTO;
import com.suzano.backend.config.service.DemandByLevelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/config/demand")
public class DemandByLevelController {

    private final DemandByLevelService service;

    public DemandByLevelController(DemandByLevelService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<DemandByLevelDTO>> getAllDemands(
            @RequestParam(required = false) Integer level
    ) {
        if (level != null) {
            return ResponseEntity.ok(service.getDemandsByLevel(level));
        }
        return ResponseEntity.ok(service.getAllDemands());
    }

    @PostMapping
    public ResponseEntity<DemandByLevelDTO> saveDemand(@Valid @RequestBody DemandByLevelRequestDTO request) {
        DemandByLevelDTO result = service.saveOrUpdateDemand(
                request.level(), request.resourceType(), request.quantity()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<DemandByLevelDTO>> saveBulkDemands(@RequestBody List<DemandByLevelRequestDTO> requests) {
        List<DemandByLevelDTO> results = requests.stream()
                .map(req -> service.saveOrUpdateDemand(req.level(), req.resourceType(), req.quantity()))
                .toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(results);
    }
    
    @PutMapping("/{level}/{resourceType}")
    public ResponseEntity<DemandByLevelDTO> updateDemand(
            @PathVariable Integer level,
            @PathVariable String resourceType,
            @Valid @RequestBody DemandByLevelRequestDTO request) {
        
        DemandByLevelDTO result = service.saveOrUpdateDemand(
                request.level(), request.resourceType(), request.quantity()
        );
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDemand(@PathVariable UUID id) {
        service.deleteDemand(id);
        return ResponseEntity.noContent().build();
    }
}
