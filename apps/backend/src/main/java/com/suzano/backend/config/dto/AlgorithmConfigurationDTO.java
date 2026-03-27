package com.suzano.backend.config.dto;

import com.suzano.core.enums.AlgorithmType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.Map;

public record AlgorithmConfigurationDTO(
        AlgorithmType algorithmType,
        @Min(value = 1, message = "Tamanho do cluster deve ser no mínimo 1 km")
        @Max(value = 10, message = "Tamanho do cluster deve ser no máximo 10 km")
        Integer clusterSize,
        Map<String, Double> weights
) {}
