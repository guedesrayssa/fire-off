package com.suzano.backend.resource.dto;

import com.suzano.core.enums.ResourceType;
import jakarta.validation.constraints.*;

import java.util.UUID;

public record CreateResourceRequestDTO(
        @NotBlank String name,
        @NotNull ResourceType type,
        @NotNull @Min(-90) @Max(90) Double latitude,
        @NotNull @Min(-180) @Max(180) Double longitude,
        @NotNull UUID baseStationId
) {}
