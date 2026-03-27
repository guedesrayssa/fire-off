package com.suzano.backend.auth.dto;

import com.suzano.core.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO para requisicao de cadastro de usuario.
 *
 * @param name     nome completo do usuario
 * @param email    email do usuario (unico no sistema)
 * @param password senha do usuario (minimo 6 caracteres)
 * @param role     papel do usuario (EXECUTIVO ou OPERADOR)
 */
public record RegisterRequestDTO(

        @NotBlank(message = "Nome é obrigatório")
        String name,

        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email invalido")
        String email,

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 6, message = "A senha deve possuir no mínimo 6 caracteres")
        String password,

        @NotNull(message = "Role é obrigatório")
        UserRole role

) {
}
