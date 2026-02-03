package com.cnpjmanager.invoice.entity;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.domain.entity.BaseEntity;
import com.cnpjmanager.domain.enums.TipoNotaFiscal;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidade Nota Fiscal.
 * Representa um registro manual de nota fiscal emitida ou recebida.
 */
@Entity
@Table(name = "notas_fiscais")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotaFiscal extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cnpj_id", nullable = false)
    private Cnpj cnpj;

    @Column(name = "empresa_contratante", nullable = false, length = 200)
    private String empresaContratante;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(name = "data_emissao", nullable = false)
    private LocalDate dataEmissao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoNotaFiscal tipo;

    @Column(length = 1000)
    private String condicoes;

    @Column(nullable = false)
    @Builder.Default
    private boolean ativo = true;
}
