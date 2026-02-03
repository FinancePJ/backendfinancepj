package com.cnpjmanager.auth.service;

import com.cnpjmanager.auth.dto.AuthResponse;
import com.cnpjmanager.auth.dto.LoginRequest;
import com.cnpjmanager.auth.dto.RefreshTokenRequest;
import com.cnpjmanager.auth.dto.RegisterRequest;
import com.cnpjmanager.auth.entity.RefreshToken;
import com.cnpjmanager.auth.repository.RefreshTokenRepository;
import com.cnpjmanager.domain.enums.Role;
import com.cnpjmanager.exception.BusinessException;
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
import java.io.FileWriter;
import java.io.IOException;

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

    // #region agent log
    private void debugLog(String hypothesisId, String location, String message, String data) {
        try (FileWriter fw = new FileWriter("/app/.cursor/debug.log", true)) {
            fw.write(String.format("{\"hypothesisId\":\"%s\",\"location\":\"%s\",\"message\":\"%s\",\"data\":\"%s\",\"timestamp\":%d}\n",
                hypothesisId, location, message, data.replace("\"", "'"), System.currentTimeMillis()));
        } catch (IOException e) { /* ignore */ }
    }
    // #endregion

    /**
     * Registra um novo usuário.
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // #region agent log
        debugLog("H1", "AuthService:register:entry", "Register called", "email=" + request.getEmail());
        // #endregion
        logger.info("Registrando novo usuário: {}", request.getEmail());

        try {
            // Verifica se email já existe
            // #region agent log
            debugLog("H2", "AuthService:register:checkEmail", "Checking if email exists", "");
            // #endregion
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("Usuário", "email", request.getEmail());
            }
            // #region agent log
            debugLog("H2", "AuthService:register:emailOk", "Email check passed", "");
            // #endregion

            // Cria o usuário
            User user = User.builder()
                    .nome(request.getNome())
                    .email(request.getEmail().toLowerCase())
                    .senha(passwordEncoder.encode(request.getSenha()))
                    .role(Role.USER)
                    .ativo(true)
                    .build();

            // #region agent log
            debugLog("H3", "AuthService:register:beforeSaveUser", "About to save user", "");
            // #endregion
            userRepository.save(user);
            // #region agent log
            debugLog("H3", "AuthService:register:afterSaveUser", "User saved", "userId=" + user.getId());
            // #endregion
            logger.info("Usuário registrado com sucesso: {}", user.getId());

            // #region agent log
            debugLog("H4", "AuthService:register:beforeGenResponse", "Generating auth response", "");
            // #endregion
            AuthResponse response = generateAuthResponse(user);
            // #region agent log
            debugLog("H4", "AuthService:register:success", "Register completed", "");
            // #endregion
            return response;
        } catch (Exception e) {
            // #region agent log
            debugLog("ERROR", "AuthService:register:exception", "Exception caught", "type=" + e.getClass().getSimpleName() + ",msg=" + e.getMessage());
            // #endregion
            throw e;
        }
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
        // #region agent log
        debugLog("H4", "AuthService:generateAuthResponse:entry", "Generating tokens", "userId=" + user.getId());
        // #endregion
        try {
            // #region agent log
            debugLog("H1", "AuthService:generateAuthResponse:beforeJwt", "About to generate JWT", "");
            // #endregion
            String accessToken = jwtService.generateAccessToken(user);
            // #region agent log
            debugLog("H1", "AuthService:generateAuthResponse:afterJwt", "JWT generated ok", "tokenLen=" + accessToken.length());
            // #endregion

            // #region agent log
            debugLog("H5", "AuthService:generateAuthResponse:beforeRefresh", "Creating refresh token", "");
            // #endregion
            RefreshToken refreshToken = createRefreshToken(user);
            // #region agent log
            debugLog("H5", "AuthService:generateAuthResponse:afterRefresh", "Refresh token created", "tokenId=" + refreshToken.getId());
            // #endregion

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
        } catch (Exception e) {
            // #region agent log
            debugLog("ERROR", "AuthService:generateAuthResponse:exception", "Exception in token gen", "type=" + e.getClass().getSimpleName() + ",msg=" + e.getMessage());
            // #endregion
            throw e;
        }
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
