package com.cnpjmanager.expense.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO para comparativo financeiro entre receitas e despesas.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComparativoFinanceiroResponse {

    private Long cnpjId;
    private int ano;
    private int mes;
    
    // Totais mensais
    private BigDecimal receitaMensal;
    private BigDecimal despesaMensal;
    private BigDecimal saldoMensal;
    
    // Totais anuais
    private BigDecimal receitaAnual;
    private BigDecimal despesaAnual;
    private BigDecimal saldoAnual;
    
    // Percentuais
    private BigDecimal percentualDespesaSobreReceita;
    private BigDecimal margemLiquida;
}
