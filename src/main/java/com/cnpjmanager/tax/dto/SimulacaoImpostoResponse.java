package com.cnpjmanager.tax.dto;

import com.cnpjmanager.domain.enums.RegimeTributario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO para resposta de simulação de impostos.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SimulacaoImpostoResponse {

    private Long cnpjId;
    private RegimeTributario regimeTributario;
    private int ano;
    private Integer mes;
    
    // Valores base
    private BigDecimal faturamentoMensal;
    private BigDecimal faturamentoAnual;
    private BigDecimal despesasAnuais;
    
    // Impostos calculados
    private BigDecimal impostoMensal;
    private BigDecimal impostoAnual;
    private BigDecimal aliquotaEfetiva;
    
    // Para MEI
    private BigDecimal dasFixoMensal;
    
    // Para Simples
    private BigDecimal faixaSimples;
    private BigDecimal aliquotaSimples;
    
    // Limites
    private BigDecimal limiteAnual;
    private BigDecimal percentualLimiteUtilizado;
    private boolean proximoDoLimite;
    
    // Detalhamento
    private String observacoes;
}
