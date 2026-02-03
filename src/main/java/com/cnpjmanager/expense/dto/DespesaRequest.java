package com.cnpjmanager.expense.dto;

import com.cnpjmanager.domain.enums.CategoriasDespesa;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO para criação/atualização de despesa.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DespesaRequest {

    @NotNull(message = "Categoria é obrigatória")
    private CategoriasDespesa categoria;

    @NotNull(message = "Valor é obrigatório")
    @Positive(message = "Valor deve ser positivo")
    private BigDecimal valor;

    @NotNull(message = "Data é obrigatória")
    private LocalDate data;

    @Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres")
    private String descricao;
}
