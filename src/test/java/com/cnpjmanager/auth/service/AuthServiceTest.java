package com.cnpjmanager.auth.service;

import com.cnpjmanager.auth.dto.AuthResponse;
import com.cnpjmanager.auth.dto.LoginRequest;
import com.cnpjmanager.auth.dto.RegisterRequest;
import com.cnpjmanager.auth.repository.RefreshTokenRepository;
import com.cnpjmanager.domain.enums.Role;
import com.cnpjmanager.exception.DuplicateResourceException;
import com.cnpjmanager.exception.UnauthorizedException;
import com.cnpjmanager.security.JwtService;
import com.cnpjmanager.user.entity.User;
import com.cnpjmanager.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setNome("João Silva");
        registerRequest.setEmail("joao@email.com");
        registerRequest.setSenha("senha123");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("joao@email.com");
        loginRequest.setSenha("senha123");

        user = User.builder()
                .nome("João Silva")
                .email("joao@email.com")
                .senha("hashedPassword")
                .role(Role.USER)
                .ativo(true)
                .build();
        user.setId(1L);
    }

    @Test
    @DisplayName("Deve registrar um novo usuário com sucesso")
    void deveRegistrarNovoUsuarioComSucesso() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtService.generateAccessToken(any(User.class))).thenReturn("accessToken");
        when(jwtService.getAccessTokenExpiration()).thenReturn(900000L);
        when(jwtService.getRefreshTokenExpiration()).thenReturn(604800000L);
        when(refreshTokenRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // Act
        AuthResponse response = authService.register(registerRequest);

        // Assert
        assertNotNull(response);
        assertEquals("Bearer", response.getTipo());
        assertEquals("accessToken", response.getAccessToken());
        assertNotNull(response.getRefreshToken());
        assertEquals("João Silva", response.getUsuario().getNome());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao registrar com email duplicado")
    void deveLancarExcecaoAoRegistrarComEmailDuplicado() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> {
            authService.register(registerRequest);
        });

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Deve realizar login com sucesso")
    void deveRealizarLoginComSucesso() {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(user, null));
        when(userRepository.findByEmailAndAtivoTrue(anyString())).thenReturn(Optional.of(user));
        when(jwtService.generateAccessToken(any(User.class))).thenReturn("accessToken");
        when(jwtService.getAccessTokenExpiration()).thenReturn(900000L);
        when(jwtService.getRefreshTokenExpiration()).thenReturn(604800000L);
        when(refreshTokenRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // Act
        AuthResponse response = authService.login(loginRequest);

        // Assert
        assertNotNull(response);
        assertEquals("accessToken", response.getAccessToken());
        assertEquals("João Silva", response.getUsuario().getNome());
    }

    @Test
    @DisplayName("Deve lançar exceção ao realizar login com credenciais inválidas")
    void deveLancarExcecaoAoRealizarLoginComCredenciaisInvalidas() {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        // Act & Assert
        assertThrows(UnauthorizedException.class, () -> {
            authService.login(loginRequest);
        });
    }
}
