package com.cnpjmanager.auth.service;

import com.cnpjmanager.auth.dto.AuthResponse;
import com.cnpjmanager.auth.dto.LoginRequest;
import com.cnpjmanager.auth.dto.RefreshTokenRequest;
import com.cnpjmanager.auth.dto.RegisterRequest;
import com.cnpjmanager.auth.entity.RefreshToken;
import com.cnpjmanager.auth.repository.RefreshTokenRepository;
import com.cnpjmanager.domain.enums.Role;
import com.cnpjmanager.exception.DuplicateResourceException;
import com.cnpjmanager.exception.UnauthorizedException;
import com.cnpjmanager.security.JwtService;
import com.cnpjmanager.user.entity.User;
import com.cnpjmanager.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Serviço de autenticação.
 * Gerencia registro, login, refresh token e logout.
 */
@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Registra um novo usuário.
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        logger.info("Registrando novo usuário: {}", request.getEmail());

        // Verifica se email já existe
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Usuário", "email", request.getEmail());
        }

        // Cria o usuário
        User user = User.builder()
                .nome(request.getNome())
                .email(request.getEmail().toLowerCase())
                .senha(passwordEncoder.encode(request.getSenha()))
                .role(Role.USER)
                .ativo(true)
                .build();

        userRepository.save(user);
        logger.info("Usuário registrado com sucesso: {}", user.getId());

        return generateAuthResponse(user);
    }

    /**
     * Realiza login do usuário.
     */
    @Transactional
    public AuthResponse login(LoginRequest request) {
        logger.info("Tentativa de login: {}", request.getEmail());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail().toLowerCase(),
                            request.getSenha()
                    )
            );
        } catch (BadCredentialsException e) {
            logger.warn("Falha no login para: {}", request.getEmail());
            throw new UnauthorizedException("Email ou senha inválidos");
        }

        User user = userRepository.findByEmailAndAtivoTrue(request.getEmail().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Email ou senha inválidos"));

        logger.info("Login realizado com sucesso: {}", user.getId());

        return generateAuthResponse(user);
    }

    /**
     * Renova o access token usando o refresh token.
     */
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        logger.info("Renovando token");

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenAndRevokedFalse(request.getRefreshToken())
                .orElseThrow(() -> new UnauthorizedException("Refresh token inválido"));

        if (refreshToken.isExpired()) {
            refreshToken.setRevoked(true);
            refreshTokenRepository.save(refreshToken);
            throw new UnauthorizedException("Refresh token expirado");
        }

        User user = refreshToken.getUser();
        
        if (!user.isAtivo()) {
            throw new UnauthorizedException("Usuário inativo");
        }

        // Revoga o refresh token atual
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        logger.info("Token renovado com sucesso para: {}", user.getId());

        return generateAuthResponse(user);
    }

    /**
     * Realiza logout do usuário revogando todos os refresh tokens.
     */
    @Transactional
    public void logout(User user) {
        logger.info("Logout do usuário: {}", user.getId());
        refreshTokenRepository.revokeAllByUser(user);
    }

    /**
     * Gera a resposta de autenticação com tokens.
     */
    private AuthResponse generateAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        RefreshToken refreshToken = createRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tipo("Bearer")
                .expiresIn(jwtService.getAccessTokenExpiration() / 1000)
                .usuario(AuthResponse.UserInfo.builder()
                        .id(user.getId())
                        .nome(user.getNome())
                        .email(user.getEmail())
                        .role(user.getRole().name())
                        .build())
                .build();
    }

    /**
     * Cria um novo refresh token para o usuário.
     */
    private RefreshToken createRefreshToken(User user) {
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(jwtService.getRefreshTokenExpiration()))
                .revoked(false)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }
}
