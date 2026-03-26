package com.suzano.backend.resource.dto;

import com.suzano.core.enums.OperationalStatus;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de requisicao para atualizacao de status de recurso.
 *
 * @param status novo status operacional (obrigatorio)
 * @param force se true, ignora validacao de transicao de estado
 */
public record UpdateResourceStatusDTO(
        @NotNull OperationalStatus status,
        Boolean force
) {}
