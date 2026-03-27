package com.suzano.backend.base.service;

import com.suzano.backend.base.dto.BaseStationResponseDTO;
import com.suzano.backend.base.dto.CreateBaseStationRequestDTO;
import com.suzano.backend.base.entity.BaseStationEntity;
import com.suzano.backend.base.repository.BaseStationRepository;
import com.suzano.backend.shared.exception.NotFoundException;
import com.suzano.backend.shared.geo.GeoPointConverter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class BaseStationService {

    private final BaseStationRepository repository;

    public BaseStationService(BaseStationRepository repository) {
        this.repository = repository;
    }

    public List<BaseStationResponseDTO> findAll() {
        return repository.findAll().stream()
                .map(BaseStationResponseDTO::from)
                .toList();
    }

    public BaseStationResponseDTO findById(UUID id) {
        BaseStationEntity entity = repository.findById(id)
                .orElseThrow(() -> NotFoundException.forEntity("Base de operacao", id));
        return BaseStationResponseDTO.from(entity);
    }

    @Transactional
    public BaseStationResponseDTO create(CreateBaseStationRequestDTO request) {
        BaseStationEntity entity = new BaseStationEntity(
                UUID.randomUUID(),
                request.name(),
                GeoPointConverter.createPoint(request.latitude(), request.longitude()),
                Instant.now()
        );

        BaseStationEntity saved = repository.save(entity);
        return BaseStationResponseDTO.from(saved);
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw NotFoundException.forEntity("Base de operacao", id);
        }
        repository.deleteById(id);
    }
}
