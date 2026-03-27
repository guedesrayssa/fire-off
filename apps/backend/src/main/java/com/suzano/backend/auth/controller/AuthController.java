package com.suzano.backend.auth.controller;

import com.suzano.backend.auth.dto.*;
import com.suzano.backend.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST para autenticacao de usuarios.
 * <p>
 * Endpoints disponiveis:
 * <ul>
 *   <li>POST /api/auth/register - Cadastro de novo usuario</li>
 *   <li>POST /api/auth/login - Login com email e senha</li>
 *   <li>POST /api/auth/refresh - Renovacao de access token</li>
 *   <li>POST /api/auth/logout - Revogacao de refresh token</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registra um novo usuario.
     *
     * @param request dados de registro (name, email, password, role)
     * @return tokens de acesso e dados do usuario
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponseDTO register(@Valid @RequestBody RegisterRequestDTO request) {
        return authService.register(request);
    }

    /**
     * Autentica um usuario existente.
     *
     * @param request dados de login (email, password)
     * @return tokens de acesso e dados do usuario
     */
    @PostMapping("/login")
    public AuthResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {
        return authService.login(request);
    }

    /**
     * Renova o access token usando um refresh token valido.
     *
     * @param request dados com o refresh token
     * @return novos tokens de acesso
     */
    @PostMapping("/refresh")
    public AuthResponseDTO refresh(@Valid @RequestBody RefreshTokenRequestDTO request) {
        return authService.refreshToken(request);
    }

    /**
     * Realiza logout revogando o refresh token.
     *
     * @param request dados com o refresh token
     */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequestDTO request) {
        authService.logout(request);
    }
}
