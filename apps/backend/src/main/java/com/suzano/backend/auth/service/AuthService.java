package com.suzano.backend.auth.service;

import com.suzano.backend.auth.dto.*;
import com.suzano.backend.auth.entity.RefreshTokenEntity;
import com.suzano.backend.auth.entity.UserEntity;
import com.suzano.backend.auth.repository.RefreshTokenRepository;
import com.suzano.backend.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Service responsavel pelas operacoes de autenticacao.
 * <p>
 * Gerencia registro, login, refresh e logout de usuarios.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.refresh-expiration}")
    private long refreshTokenExpiration;

    public AuthService(
        UserRepository userRepository,
        RefreshTokenRepository refreshTokenRepository,
        JwtService jwtService,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Registra um novo usuario no sistema.
     *
     * @param request dados de registro
     * @return tokens de acesso e dados do usuario
     * @throws IllegalArgumentException se o email ja estiver cadastrado
     */
    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email ja cadastrado: " + request.email());
        }

        UserEntity user = new UserEntity(
                request.name(),
                request.email(),
                passwordEncoder.encode(request.password()),
                request.role()
        );

        user = userRepository.save(user);

        return generateTokens(user);
    }

    /**
     * Autentica um usuario existente.
     *
     * @param request dados de login (email + senha)
     * @return tokens de acesso e dados do usuario
     * @throws BadCredentialsException se as credenciais forem invalidas
     */
    @Transactional
    public AuthResponseDTO login(LoginRequestDTO request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Credenciais invalidas"));

        // Remove refresh tokens antigos do usuario (rotacao de tokens)
        refreshTokenRepository.deleteByUserId(user.getId());

        return generateTokens(user);
    }

    /**
     * Renova o access token usando um refresh token valido.
     *
     * @param request dados com o refresh token
     * @return novos tokens de acesso
     * @throws BadCredentialsException se o refresh token for invalido ou expirado
     */
    @Transactional
    public AuthResponseDTO refreshToken(RefreshTokenRequestDTO request) {
        RefreshTokenEntity refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new BadCredentialsException("Refresh token invalido"));

        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new BadCredentialsException("Refresh token expirado");
        }

        UserEntity user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new BadCredentialsException("Usuario nao encontrado"));

        // Rotacao: remove o token antigo e gera um novo
        refreshTokenRepository.delete(refreshToken);

        return generateTokens(user);
    }

    /**
     * Revoga o refresh token (logout).
     *
     * @param request dados com o refresh token
     */
    @Transactional
    public void logout(RefreshTokenRequestDTO request) {
        refreshTokenRepository.findByToken(request.refreshToken())
                .ifPresent(refreshTokenRepository::delete);
    }

    /**
     * Gera um par de tokens (access + refresh) para o usuario.
     */
    private AuthResponseDTO generateTokens(UserEntity user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshTokenValue = jwtService.generateRefreshToken();

        RefreshTokenEntity refreshToken = new RefreshTokenEntity(
                refreshTokenValue,
                user.getId(),
                Instant.now().plusMillis(refreshTokenExpiration)
        );
        refreshTokenRepository.save(refreshToken);

        return AuthResponseDTO.of(
                accessToken,
                refreshTokenValue,
                jwtService.getAccessTokenExpiration(),
                user
        );
    }
}
