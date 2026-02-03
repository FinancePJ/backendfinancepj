package com.cnpjmanager.timeline.entity;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.domain.entity.BaseEntity;
import com.cnpjmanager.domain.enums.TipoEvento;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entidade Evento Timeline.
 * Representa um evento na timeline contábil de um CNPJ.
 */
@Entity
@Table(name = "eventos_timeline")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventoTimeline extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cnpj_id", nullable = false)
    private Cnpj cnpj;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEvento tipo;

    @Column(nullable = false, length = 500)
    private String descricao;

    @Column(precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(name = "entidade_id")
    private Long entidadeId;

    @Column(name = "entidade_tipo", length = 50)
    private String entidadeTipo;
}
