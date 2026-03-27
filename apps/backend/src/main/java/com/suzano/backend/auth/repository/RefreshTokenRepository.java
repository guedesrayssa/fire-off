package com.suzano.backend.auth.repository;

import com.suzano.backend.auth.entity.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio JPA para a entidade {@link RefreshTokenEntity}.
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, UUID> {

    /**
     * Busca refresh token pelo valor do token.
     *
     * @param token valor do token
     * @return Optional com o refresh token, se encontrado
     */
    Optional<RefreshTokenEntity> findByToken(String token);

    /**
     * Remove todos os refresh tokens de um usuário.
     * Usado em logout e rotação de tokens.
     *
     * @param userId ID do usuário
     */
    void deleteByUserId(UUID userId);
}
