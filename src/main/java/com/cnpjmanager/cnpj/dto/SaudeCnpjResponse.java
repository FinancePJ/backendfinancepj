package com.cnpjmanager.cnpj.dto;

import com.cnpjmanager.domain.enums.StatusSaude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO para resposta da saúde do CNPJ.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaudeCnpjResponse {

    private Long cnpjId;
    private int score;
    private StatusSaude status;
    private String statusDescricao;
    
    // Detalhamento do cálculo
    private BigDecimal percentualLimiteUtilizado;
    private int pontuacaoLimite;
    
    private BigDecimal relacaoReceitaDespesa;
    private int pontuacaoRelacao;
    
    private int mesesComFaturamento;
    private int pontuacaoRegularidade;
    
    // Alertas ativos
    private int alertasNaoLidos;
    
    // Recomendações
    private List<String> recomendacoes;
}
