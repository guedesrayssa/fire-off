package com.suzano.backend.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO para requisicao de refresh de token.
 *
 * @param refreshToken o refresh token atual
 */
public record RefreshTokenRequestDTO(

        @NotBlank(message = "Refresh token e obrigatorio")
        String refreshToken

) {
}
