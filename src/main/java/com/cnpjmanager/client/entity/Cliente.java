package com.cnpjmanager.client.entity;

import com.cnpjmanager.cnpj.entity.Cnpj;
import com.cnpjmanager.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * Entidade Cliente.
 * Representa um cliente vinculado a um CNPJ.
 */
@Entity
@Table(name = "clientes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cliente extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 18)
    private String documento; // CPF ou CNPJ

    @Column(length = 150)
    private String email;

    @Column(length = 20)
    private String telefone;

    @Column(nullable = false)
    @Builder.Default
    private boolean ativo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cnpj_id", nullable = false)
    private Cnpj cnpj;
}
