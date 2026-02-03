package com.cnpjmanager.timeline.dto;

import com.cnpjmanager.domain.enums.TipoEvento;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para resposta de eventos da timeline.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventoTimelineResponse {

    private Long id;
    private Long cnpjId;
    private TipoEvento tipo;
    private String tipoDescricao;
    private String descricao;
    private BigDecimal valor;
    private Long entidadeId;
    private String entidadeTipo;
    private LocalDateTime criadoEm;
}
