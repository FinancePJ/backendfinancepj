package com.cnpjmanager.invoice.dto;

import com.cnpjmanager.domain.enums.TipoNotaFiscal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO para resposta de dados da nota fiscal.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotaFiscalResponse {

    private Long id;
    private Long cnpjId;
    private String empresaContratante;
    private BigDecimal valor;
    private LocalDate dataEmissao;
    private TipoNotaFiscal tipo;
    private String tipoDescricao;
    private String condicoes;
    private boolean ativo;
    private LocalDateTime criadoEm;
}
