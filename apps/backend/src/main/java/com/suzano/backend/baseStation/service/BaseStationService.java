package com.suzano.backend.baseStation.service;

import com.suzano.backend.baseStation.dto.BaseStationResponseDTO;
import com.suzano.backend.baseStation.entity.BaseStationEntity;
import com.suzano.backend.baseStation.repository.BaseStationRepository;
import com.suzano.backend.shared.exception.NotFoundException;
import org.springframework.stereotype.Service;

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
}
