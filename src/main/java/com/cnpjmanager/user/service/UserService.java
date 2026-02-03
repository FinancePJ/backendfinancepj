package com.cnpjmanager.user.service;

import com.cnpjmanager.exception.BusinessException;
import com.cnpjmanager.exception.ResourceNotFoundException;
import com.cnpjmanager.user.dto.UpdateUserRequest;
import com.cnpjmanager.user.dto.UserResponse;
import com.cnpjmanager.user.entity.User;
import com.cnpjmanager.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço de usuários.
 */
@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Retorna os dados do usuário.
     */
    @Transactional(readOnly = true)
    public UserResponse getUser(User user) {
        return mapToResponse(user);
    }

    /**
     * Atualiza os dados do usuário.
     */
    @Transactional
    public UserResponse updateUser(User user, UpdateUserRequest request) {
        logger.info("Atualizando usuário: {}", user.getId());

        if (request.getNome() != null && !request.getNome().isBlank()) {
            user.setNome(request.getNome());
        }

        if (request.getNovaSenha() != null && !request.getNovaSenha().isBlank()) {
            if (request.getSenhaAtual() == null || request.getSenhaAtual().isBlank()) {
                throw new BusinessException("Senha atual é obrigatória para alterar a senha");
            }

            if (!passwordEncoder.matches(request.getSenhaAtual(), user.getSenha())) {
                throw new BusinessException("Senha atual incorreta");
            }

            user.setSenha(passwordEncoder.encode(request.getNovaSenha()));
        }

        userRepository.save(user);
        logger.info("Usuário atualizado: {}", user.getId());

        return mapToResponse(user);
    }

    /**
     * Desativa o usuário (soft delete).
     */
    @Transactional
    public void deactivateUser(User user) {
        logger.info("Desativando usuário: {}", user.getId());
        user.setAtivo(false);
        userRepository.save(user);
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .nome(user.getNome())
                .email(user.getEmail())
                .role(user.getRole().name())
                .ativo(user.isAtivo())
                .criadoEm(user.getCriadoEm())
                .build();
    }
}
