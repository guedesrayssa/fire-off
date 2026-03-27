package com.suzano.backend.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para atualizacao de senha do usuario.
 */
public record UpdatePasswordRequestDTO(
        @NotBlank(message = "Senha atual e obrigatoria")
        String currentPassword,

        @NotBlank(message = "Nova senha e obrigatoria")
        @Size(min = 8, message = "Nova senha deve ter no minimo 8 caracteres")
        String newPassword
) {
}
