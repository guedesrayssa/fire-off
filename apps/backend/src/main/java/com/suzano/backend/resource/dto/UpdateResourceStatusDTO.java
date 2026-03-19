package com.suzano.backend.resource.dto;

import com.suzano.core.enums.OperationalStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateResourceStatusDTO(
        @NotNull OperationalStatus status,
        Boolean force
) {}
