package com.suzano.backend.auth.repository;

import com.suzano.backend.auth.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio JPA para a entidade {@link UserEntity}.
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    /**
     * Busca usuário por email.
     *
     * @param email email do usuário
     * @return Optional com o usuário, se encontrado
     */
    Optional<UserEntity> findByEmail(String email);

    /**
     * Verifica se existe um usuário com o email especificado.
     *
     * @param email email a verificar
     * @return true se o email ja esta cadastrado
     */
    boolean existsByEmail(String email);
}
