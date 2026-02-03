package com.cnpjmanager.revenue.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO para resposta de dados da receita.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReceitaResponse {

    private Long id;
    private Long cnpjId;
    private Long clienteId;
    private String clienteNome;
    private BigDecimal valor;
    private LocalDate data;
    private String descricao;
    private boolean ativo;
    private LocalDateTime criadoEm;
}
