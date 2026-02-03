package com.cnpjmanager.invoice.dto;

import com.cnpjmanager.domain.enums.TipoNotaFiscal;
import jakarta.validation.constraints.NotBlank;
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
 * DTO para criação/atualização de nota fiscal.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotaFiscalRequest {

    @NotBlank(message = "Empresa contratante é obrigatória")
    @Size(max = 200, message = "Empresa contratante deve ter no máximo 200 caracteres")
    private String empresaContratante;

    @NotNull(message = "Valor é obrigatório")
    @Positive(message = "Valor deve ser positivo")
    private BigDecimal valor;

    @NotNull(message = "Data de emissão é obrigatória")
    private LocalDate dataEmissao;

    @NotNull(message = "Tipo de nota fiscal é obrigatório")
    private TipoNotaFiscal tipo;

    @Size(max = 1000, message = "Condições deve ter no máximo 1000 caracteres")
    private String condicoes;
}
