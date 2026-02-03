package com.cnpjmanager.expense.dto;

import com.cnpjmanager.domain.enums.CategoriasDespesa;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO para resposta de dados da despesa.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DespesaResponse {

    private Long id;
    private Long cnpjId;
    private CategoriasDespesa categoria;
    private String categoriaDescricao;
    private BigDecimal valor;
    private LocalDate data;
    private String descricao;
    private boolean ativo;
    private LocalDateTime criadoEm;
}
