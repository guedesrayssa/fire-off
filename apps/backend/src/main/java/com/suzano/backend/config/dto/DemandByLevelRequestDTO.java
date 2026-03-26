package com.suzano.backend.config.dto;

import com.suzano.core.enums.ResourceType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Range;

public record DemandByLevelRequestDTO(
        @NotNull @Range(min = 1, max = 6) Integer level,
        @NotNull ResourceType resourceType,
        @NotNull @Min(0) Integer quantity
) {}
