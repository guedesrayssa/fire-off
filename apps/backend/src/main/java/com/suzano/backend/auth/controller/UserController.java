package com.suzano.backend.auth.controller;

import com.suzano.backend.auth.dto.*;
import com.suzano.backend.auth.entity.UserEntity;
import com.suzano.backend.auth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST para operacoes de usuario.
 * <p>
 * Endpoints disponiveis:
 * <ul>
 *   <li>GET /api/users/me - Obter dados do usuario autenticado</li>
 *   <li>PUT /api/users/me/profile - Atualizar nome</li>
 *   <li>PUT /api/users/me/email - Atualizar email</li>
 *   <li>PUT /api/users/me/password - Atualizar senha</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Retorna os dados do usuario autenticado.
     */
    @GetMapping("/me")
    public UserResponseDTO getMe(@AuthenticationPrincipal UserEntity user) {
        return userService.getUser(user.getId());
    }

    /**
     * Atualiza o nome do usuario.
     */
    @PutMapping("/me/profile")
    public UserResponseDTO updateProfile(
            @AuthenticationPrincipal UserEntity user,
            @Valid @RequestBody UpdateProfileRequestDTO request
    ) {
        return userService.updateProfile(user.getId(), request);
    }

    /**
     * Atualiza o email do usuario.
     */
    @PutMapping("/me/email")
    public UserResponseDTO updateEmail(
            @AuthenticationPrincipal UserEntity user,
            @Valid @RequestBody UpdateEmailRequestDTO request
    ) {
        return userService.updateEmail(user.getId(), request);
    }

    /**
     * Atualiza a senha do usuario.
     */
    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updatePassword(
            @AuthenticationPrincipal UserEntity user,
            @Valid @RequestBody UpdatePasswordRequestDTO request
    ) {
        userService.updatePassword(user.getId(), request);
    }
}
