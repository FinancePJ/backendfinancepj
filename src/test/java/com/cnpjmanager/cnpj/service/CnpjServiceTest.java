package com.cnpjmanager.cnpj.service;

import com.cnpjmanager.cnpj.dto.CnpjRequest;
import com.cnpjmanager.cnpj.dto.CnpjResponse;
import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.cnpj.repository.CnpjRepository;
import com.cnpjmanager.domain.enums.RegimeTributario;
import com.cnpjmanager.domain.enums.Role;
import com.cnpjmanager.domain.enums.TipoCnpj;
import com.cnpjmanager.exception.DuplicateResourceException;
import com.cnpjmanager.exception.ResourceNotFoundException;
import com.cnpjmanager.timeline.service.TimelineService;
import com.cnpjmanager.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CnpjServiceTest {

    @Mock
    private CnpjRepository cnpjRepository;

    @Mock
    private TimelineService timelineService;

    @InjectMocks
    private CnpjService cnpjService;

    private User user;
    private CnpjRequest cnpjRequest;
    private Cnpj cnpj;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .nome("João Silva")
                .email("joao@email.com")
                .senha("hashedPassword")
                .role(Role.USER)
                .ativo(true)
                .build();
        user.setId(1L);

        cnpjRequest = new CnpjRequest();
        cnpjRequest.setRazaoSocial("Empresa Teste LTDA");
        cnpjRequest.setNomeFantasia("Empresa Teste");
        cnpjRequest.setCnpj("12.345.678/0001-90");
        cnpjRequest.setTipoCnpj(TipoCnpj.MEI);
        cnpjRequest.setRegimeTributario(RegimeTributario.MEI);
        cnpjRequest.setDataAbertura(LocalDate.of(2023, 1, 1));

        cnpj = Cnpj.builder()
                .razaoSocial("Empresa Teste LTDA")
                .nomeFantasia("Empresa Teste")
                .cnpj("12345678000190")
                .tipoCnpj(TipoCnpj.MEI)
                .regimeTributario(RegimeTributario.MEI)
                .dataAbertura(LocalDate.of(2023, 1, 1))
                .ativo(true)
                .user(user)
                .build();
        cnpj.setId(1L);
    }

    @Test
    @DisplayName("Deve criar um CNPJ com sucesso")
    void deveCriarCnpjComSucesso() {
        // Arrange
        when(cnpjRepository.existsByCnpjAndUser(anyString(), any(User.class))).thenReturn(false);
        when(cnpjRepository.save(any(Cnpj.class))).thenReturn(cnpj);
        doNothing().when(timelineService).registrarEvento(any(), any(), any(), any(), any(), any());

        // Act
        CnpjResponse response = cnpjService.criar(user, cnpjRequest);

        // Assert
        assertNotNull(response);
        assertEquals("Empresa Teste LTDA", response.getRazaoSocial());
        assertEquals(TipoCnpj.MEI, response.getTipoCnpj());
        verify(cnpjRepository).save(any(Cnpj.class));
        verify(timelineService).registrarEvento(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("Deve lançar exceção ao criar CNPJ duplicado")
    void deveLancarExcecaoAoCriarCnpjDuplicado() {
        // Arrange
        when(cnpjRepository.existsByCnpjAndUser(anyString(), any(User.class))).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> {
            cnpjService.criar(user, cnpjRequest);
        });

        verify(cnpjRepository, never()).save(any(Cnpj.class));
    }

    @Test
    @DisplayName("Deve listar CNPJs do usuário com paginação")
    void deveListarCnpjsDoUsuarioComPaginacao() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Cnpj> page = new PageImpl<>(List.of(cnpj), pageable, 1);
        when(cnpjRepository.findByUserAndAtivoTrue(user, pageable)).thenReturn(page);

        // Act
        Page<CnpjResponse> response = cnpjService.listar(user, pageable);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals("Empresa Teste LTDA", response.getContent().get(0).getRazaoSocial());
    }

    @Test
    @DisplayName("Deve buscar CNPJ por ID")
    void deveBuscarCnpjPorId() {
        // Arrange
        when(cnpjRepository.findByIdAndUserAndAtivoTrue(1L, user)).thenReturn(Optional.of(cnpj));

        // Act
        CnpjResponse response = cnpjService.buscarPorId(user, 1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Empresa Teste LTDA", response.getRazaoSocial());
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar CNPJ inexistente")
    void deveLancarExcecaoAoBuscarCnpjInexistente() {
        // Arrange
        when(cnpjRepository.findByIdAndUserAndAtivoTrue(999L, user)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            cnpjService.buscarPorId(user, 999L);
        });
    }

    @Test
    @DisplayName("Deve excluir CNPJ com soft delete")
    void deveExcluirCnpjComSoftDelete() {
        // Arrange
        when(cnpjRepository.findByIdAndUserAndAtivoTrue(1L, user)).thenReturn(Optional.of(cnpj));
        when(cnpjRepository.save(any(Cnpj.class))).thenReturn(cnpj);

        // Act
        cnpjService.excluir(user, 1L);

        // Assert
        assertFalse(cnpj.isAtivo());
        verify(cnpjRepository).save(cnpj);
    }
}
