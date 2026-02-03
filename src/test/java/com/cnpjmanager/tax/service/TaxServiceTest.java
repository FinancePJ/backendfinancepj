package com.cnpjmanager.tax.service;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.cnpj.service.CnpjService;
import com.cnpjmanager.config.TaxConfig;
import com.cnpjmanager.domain.enums.RegimeTributario;
import com.cnpjmanager.domain.enums.Role;
import com.cnpjmanager.domain.enums.TipoCnpj;
import com.cnpjmanager.expense.repository.DespesaRepository;
import com.cnpjmanager.revenue.repository.ReceitaRepository;
import com.cnpjmanager.tax.dto.SimulacaoImpostoRequest;
import com.cnpjmanager.tax.dto.SimulacaoImpostoResponse;
import com.cnpjmanager.timeline.service.TimelineService;
import com.cnpjmanager.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaxServiceTest {

    @Mock
    private ReceitaRepository receitaRepository;

    @Mock
    private DespesaRepository despesaRepository;

    @Mock
    private CnpjService cnpjService;

    @Mock
    private TimelineService timelineService;

    @Mock
    private TaxConfig taxConfig;

    @Mock
    private TaxConfig.MeiConfig meiConfig;

    @Mock
    private TaxConfig.SimplesConfig simplesConfig;

    @InjectMocks
    private TaxService taxService;

    private User user;
    private Cnpj cnpjMei;
    private Cnpj cnpjSimples;
    private SimulacaoImpostoRequest request;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .nome("João Silva")
                .email("joao@email.com")
                .role(Role.USER)
                .build();
        user.setId(1L);

        cnpjMei = Cnpj.builder()
                .razaoSocial("MEI Teste")
                .cnpj("12345678000190")
                .tipoCnpj(TipoCnpj.MEI)
                .regimeTributario(RegimeTributario.MEI)
                .ativo(true)
                .user(user)
                .build();
        cnpjMei.setId(1L);

        cnpjSimples = Cnpj.builder()
                .razaoSocial("Simples Teste")
                .cnpj("98765432000190")
                .tipoCnpj(TipoCnpj.MICROEMPRESA)
                .regimeTributario(RegimeTributario.SIMPLES)
                .ativo(true)
                .user(user)
                .build();
        cnpjSimples.setId(2L);

        request = new SimulacaoImpostoRequest();
        request.setAno(2024);
        request.setMes(6);
    }

    @Test
    @DisplayName("Deve simular impostos para MEI corretamente")
    void deveSimularImpostosParaMeiCorretamente() {
        // Arrange
        when(cnpjService.getCnpjByIdAndUser(1L, user)).thenReturn(cnpjMei);
        when(receitaRepository.sumByCnpjAndAno(cnpjMei, 2024)).thenReturn(new BigDecimal("50000"));
        when(receitaRepository.sumByCnpjAndAnoAndMes(cnpjMei, 2024, 6)).thenReturn(new BigDecimal("5000"));
        when(despesaRepository.sumByCnpjAndAno(cnpjMei, 2024)).thenReturn(new BigDecimal("10000"));
        when(taxConfig.getMei()).thenReturn(meiConfig);
        when(meiConfig.getDasFixo()).thenReturn(new BigDecimal("71.60"));
        when(meiConfig.getLimiteAnual()).thenReturn(new BigDecimal("81000"));
        doNothing().when(timelineService).registrarEvento(any(), any(), any(), any(), any(), any());

        // Act
        SimulacaoImpostoResponse response = taxService.simular(user, 1L, request);

        // Assert
        assertNotNull(response);
        assertEquals(RegimeTributario.MEI, response.getRegimeTributario());
        assertEquals(new BigDecimal("71.60"), response.getDasFixoMensal());
        assertEquals(new BigDecimal("50000"), response.getFaturamentoAnual());
        assertFalse(response.isProximoDoLimite());
    }

    @Test
    @DisplayName("Deve identificar quando MEI está próximo do limite")
    void deveIdentificarQuandoMeiEstaProximoDoLimite() {
        // Arrange
        when(cnpjService.getCnpjByIdAndUser(1L, user)).thenReturn(cnpjMei);
        when(receitaRepository.sumByCnpjAndAno(cnpjMei, 2024)).thenReturn(new BigDecimal("70000"));
        when(receitaRepository.sumByCnpjAndAnoAndMes(cnpjMei, 2024, 6)).thenReturn(new BigDecimal("7000"));
        when(despesaRepository.sumByCnpjAndAno(cnpjMei, 2024)).thenReturn(new BigDecimal("10000"));
        when(taxConfig.getMei()).thenReturn(meiConfig);
        when(meiConfig.getDasFixo()).thenReturn(new BigDecimal("71.60"));
        when(meiConfig.getLimiteAnual()).thenReturn(new BigDecimal("81000"));
        doNothing().when(timelineService).registrarEvento(any(), any(), any(), any(), any(), any());

        // Act
        SimulacaoImpostoResponse response = taxService.simular(user, 1L, request);

        // Assert
        assertTrue(response.isProximoDoLimite());
        assertTrue(response.getPercentualLimiteUtilizado().compareTo(new BigDecimal("80")) >= 0);
    }

    @Test
    @DisplayName("Deve simular impostos para Simples Nacional corretamente")
    void deveSimularImpostosParaSimplesCorretamente() {
        // Arrange
        when(cnpjService.getCnpjByIdAndUser(2L, user)).thenReturn(cnpjSimples);
        when(receitaRepository.sumByCnpjAndAno(cnpjSimples, 2024)).thenReturn(new BigDecimal("150000"));
        when(receitaRepository.sumByCnpjAndAnoAndMes(cnpjSimples, 2024, 6)).thenReturn(new BigDecimal("15000"));
        when(despesaRepository.sumByCnpjAndAno(cnpjSimples, 2024)).thenReturn(new BigDecimal("50000"));
        when(taxConfig.getSimples()).thenReturn(simplesConfig);
        when(simplesConfig.getLimiteAnual()).thenReturn(new BigDecimal("4800000"));
        doNothing().when(timelineService).registrarEvento(any(), any(), any(), any(), any(), any());

        // Act
        SimulacaoImpostoResponse response = taxService.simular(user, 2L, request);

        // Assert
        assertNotNull(response);
        assertEquals(RegimeTributario.SIMPLES, response.getRegimeTributario());
        assertNotNull(response.getAliquotaSimples());
        assertFalse(response.isProximoDoLimite());
    }
}
