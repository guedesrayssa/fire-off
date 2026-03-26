package com.suzano.backend.config.service;

import com.suzano.backend.config.dto.DemandByLevelDTO;
import com.suzano.backend.config.entity.DemandByLevelEntity;
import com.suzano.backend.config.repository.DemandByLevelRepository;
import com.suzano.core.enums.ResourceType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DemandByLevelService {

    private final DemandByLevelRepository repository;

    public DemandByLevelService(DemandByLevelRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<DemandByLevelDTO> getAllDemands() {
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DemandByLevelDTO> getDemandsByLevel(Integer level) {
        return repository.findByLevel(level).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public DemandByLevelDTO saveOrUpdateDemand(Integer level, ResourceType type, Integer quantity) {
        Optional<DemandByLevelEntity> existing = repository.findByLevelAndResourceType(level, type);

        DemandByLevelEntity entity;
        if (existing.isPresent()) {
            entity = existing.get();
            entity.setQuantity(quantity);
        } else {
            entity = new DemandByLevelEntity(level, type, quantity);
        }

        entity = repository.save(entity);
        return toDto(entity);
    }

    @Transactional
    public void deleteDemand(UUID id) {
        repository.deleteById(id);
    }

    private DemandByLevelDTO toDto(DemandByLevelEntity entity) {
        return new DemandByLevelDTO(
                entity.getId(),
                entity.getLevel(),
                entity.getResourceType(),
                entity.getQuantity()
        );
    }
}
