package com.suzano.backend.auth.service;

import com.suzano.backend.auth.dto.UpdateEmailRequestDTO;
import com.suzano.backend.auth.dto.UpdatePasswordRequestDTO;
import com.suzano.backend.auth.dto.UpdateProfileRequestDTO;
import com.suzano.backend.auth.dto.UserResponseDTO;
import com.suzano.backend.auth.entity.UserEntity;
import com.suzano.backend.auth.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service responsavel pelas operacoes de usuario.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Busca os dados do usuario pelo ID.
     */
    public UserResponseDTO getUser(UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("Usuario nao encontrado"));
        return UserResponseDTO.from(user);
    }

    /**
     * Atualiza o nome do usuario.
     */
    @Transactional
    public UserResponseDTO updateProfile(UUID userId, UpdateProfileRequestDTO request) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("Usuario nao encontrado"));

        user.setName(request.name());
        user = userRepository.save(user);

        return UserResponseDTO.from(user);
    }

    /**
     * Atualiza o email do usuario.
     */
    @Transactional
    public UserResponseDTO updateEmail(UUID userId, UpdateEmailRequestDTO request) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("Usuario nao encontrado"));

        if (userRepository.existsByEmail(request.email()) && !user.getEmail().equals(request.email())) {
            throw new IllegalArgumentException("Email ja cadastrado: " + request.email());
        }

        user.setEmail(request.email());
        user = userRepository.save(user);

        return UserResponseDTO.from(user);
    }

    /**
     * Atualiza a senha do usuario.
     */
    @Transactional
    public void updatePassword(UUID userId, UpdatePasswordRequestDTO request) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("Usuario nao encontrado"));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Senha atual incorreta");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }
}
