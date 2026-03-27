package com.suzano.backend.config.service;

import com.suzano.backend.config.dto.AlgorithmConfigurationDTO;
import com.suzano.backend.config.entity.AlgorithmConfigurationEntity;
import com.suzano.backend.config.repository.AlgorithmConfigurationRepository;
import com.suzano.core.enums.AlgorithmType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class AlgorithmConfigurationService {

    private final AlgorithmConfigurationRepository repository;

    public AlgorithmConfigurationService(AlgorithmConfigurationRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public AlgorithmConfigurationDTO getConfiguration() {
        AlgorithmConfigurationEntity entity = repository.findById(1)
                .orElseGet(this::createDefaultConfiguration);
        return new AlgorithmConfigurationDTO(
                entity.getAlgorithmType(),
                entity.getClusterSize(),
                entity.getWeights()
        );
    }

    @Transactional
    public AlgorithmConfigurationDTO updateConfiguration(AlgorithmConfigurationDTO dto) {
        AlgorithmConfigurationEntity entity = repository.findById(1)
                .orElseGet(this::createDefaultConfiguration);

        if (dto.algorithmType() != null) {
            entity.setAlgorithmType(dto.algorithmType());
        }
        if (dto.clusterSize() != null) {
            entity.setClusterSize(dto.clusterSize());
        }
        if (dto.weights() != null) {
            entity.setWeights(dto.weights());
        }

        entity = repository.save(entity);

        return new AlgorithmConfigurationDTO(
                entity.getAlgorithmType(),
                entity.getClusterSize(),
                entity.getWeights()
        );
    }

    private AlgorithmConfigurationEntity createDefaultConfiguration() {
        Map<String, Double> defaultWeights = new HashMap<>();
        defaultWeights.put("distance", 1.0);
        defaultWeights.put("severity", 1.0);

        AlgorithmConfigurationEntity defaultEntity = new AlgorithmConfigurationEntity(
                AlgorithmType.SUCCESSIVE_SHORTEST_PATH,
                5,  // Valor padrão: 5 km (range válido: 1-10 km)
                defaultWeights
        );
        return repository.save(defaultEntity);
    }
}
