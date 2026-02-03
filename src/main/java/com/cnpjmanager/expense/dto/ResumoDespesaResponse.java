package com.cnpjmanager.expense.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO para resumo de despesas.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumoDespesaResponse {

    private Long cnpjId;
    private int ano;
    private int mes;
    private BigDecimal totalMensal;
    private BigDecimal totalAnual;
    private int quantidadeDespesas;
}
