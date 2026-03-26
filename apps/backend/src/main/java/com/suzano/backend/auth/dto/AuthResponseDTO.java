package com.suzano.backend.auth.dto;

import com.suzano.backend.auth.entity.UserEntity;
import com.suzano.core.enums.UserRole;

import java.util.UUID;

/**
 * DTO de resposta de autenticacao.
 * <p>
 * Retornado apos login, registro e refresh de token.
 *
 * @param accessToken  JWT de acesso
 * @param refreshToken token para renovacao do JWT
 * @param expiresIn    tempo de expiracao do access token em milissegundos
 * @param tokenType    tipo do token (sempre "Bearer")
 * @param user         dados do usuario autenticado
 */
public record AuthResponseDTO(
        String accessToken,
        String refreshToken,
        long expiresIn,
        String tokenType,
        UserDTO user
) {

    /**
     * DTO com dados publicos do usuario.
     */
    public record UserDTO(
            UUID id,
            String name,
            String email,
            UserRole role
    ) {
        public static UserDTO from(UserEntity entity) {
            return new UserDTO(
                    entity.getId(),
                    entity.getName(),
                    entity.getEmail(),
                    entity.getRole()
            );
        }
    }

    public static AuthResponseDTO of(String accessToken, String refreshToken, long expiresIn, UserEntity user) {
        return new AuthResponseDTO(
                accessToken,
                refreshToken,
                expiresIn,
                "Bearer",
                UserDTO.from(user)
        );
    }
}
