package com.cnpjmanager.alert.dto;

import com.cnpjmanager.domain.enums.TipoAlerta;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para resposta de alertas.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertaResponse {

    private Long id;
    private Long cnpjId;
    private TipoAlerta tipo;
    private String tipoDescricao;
    private String mensagem;
    private BigDecimal faturamentoAtual;
    private BigDecimal limiteAnual;
    private BigDecimal percentualUtilizado;
    private boolean lido;
    private LocalDateTime criadoEm;
}
