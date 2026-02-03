package com.cnpjmanager.expense.entity;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.domain.entity.BaseEntity;
import com.cnpjmanager.domain.enums.CategoriasDespesa;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidade Despesa.
 * Representa um registro de gasto vinculado a um CNPJ.
 */
@Entity
@Table(name = "despesas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Despesa extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cnpj_id", nullable = false)
    private Cnpj cnpj;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriasDespesa categoria;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private LocalDate data;

    @Column(length = 500)
    private String descricao;

    @Column(nullable = false)
    @Builder.Default
    private boolean ativo = true;
}
