package com.cnpjmanager.alert.entity;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.domain.entity.BaseEntity;
import com.cnpjmanager.domain.enums.TipoAlerta;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entidade Alerta.
 * Representa um alerta de limite gerado para um CNPJ.
 */
@Entity
@Table(name = "alertas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Alerta extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cnpj_id", nullable = false)
    private Cnpj cnpj;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoAlerta tipo;

    @Column(nullable = false, length = 500)
    private String mensagem;

    @Column(name = "faturamento_atual", precision = 15, scale = 2)
    private BigDecimal faturamentoAtual;

    @Column(name = "limite_anual", precision = 15, scale = 2)
    private BigDecimal limiteAnual;

    @Column(name = "percentual_utilizado", precision = 5, scale = 2)
    private BigDecimal percentualUtilizado;

    @Column(nullable = false)
    @Builder.Default
    private boolean lido = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean ativo = true;
}
