package com.suzano.backend.auth.dto;

import com.suzano.backend.auth.entity.UserEntity;
import com.suzano.core.enums.UserRole;

import java.util.UUID;

/**
 * DTO com dados publicos do usuario.
 */
public record UserResponseDTO(
        UUID id,
        String name,
        String email,
        UserRole role
) {
    public static UserResponseDTO from(UserEntity entity) {
        return new UserResponseDTO(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getRole()
        );
    }
}
