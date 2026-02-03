package com.cnpjmanager.tax.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO para requisição de simulação de impostos.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SimulacaoImpostoRequest {

    @NotNull(message = "Ano é obrigatório")
    @Min(value = 2020, message = "Ano deve ser no mínimo 2020")
    @Max(value = 2100, message = "Ano deve ser no máximo 2100")
    private Integer ano;

    @Min(value = 1, message = "Mês deve ser entre 1 e 12")
    @Max(value = 12, message = "Mês deve ser entre 1 e 12")
    private Integer mes;
}
