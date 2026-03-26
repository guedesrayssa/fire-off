package com.suzano.backend.config.dto;

import com.suzano.core.enums.AlgorithmType;

import java.util.Map;

public record AlgorithmConfigurationDTO(
        AlgorithmType algorithmType,
        Integer clusterSize,
        Map<String, Double> weights
) {}
