package com.suzano.backend.config.dto;

import com.suzano.core.enums.ResourceType;

import java.util.UUID;

public record DemandByLevelDTO(
        UUID id,
        Integer level,
        ResourceType resourceType,
        Integer quantity
) {}
