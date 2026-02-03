package com.cnpjmanager.cnpj.entity;

import com.cnpjmanager.client.entity.Cliente;
import com.cnpjmanager.domain.entity.BaseEntity;
import com.cnpjmanager.domain.enums.RegimeTributario;
import com.cnpjmanager.domain.enums.TipoCnpj;
import com.cnpjmanager.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade CNPJ.
 * Representa uma empresa/CNPJ vinculada a um usuário.
 */
@Entity
@Table(name = "cnpjs", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"cnpj", "user_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cnpj extends BaseEntity {

    @Column(name = "razao_social", nullable = false, length = 200)
    private String razaoSocial;

    @Column(name = "nome_fantasia", length = 200)
    private String nomeFantasia;

    @Column(nullable = false, length = 18)
    private String cnpj;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cnpj", nullable = false)
    private TipoCnpj tipoCnpj;

    @Enumerated(EnumType.STRING)
    @Column(name = "regime_tributario", nullable = false)
    private RegimeTributario regimeTributario;

    @Column(name = "data_abertura")
    private LocalDate dataAbertura;

    @Column(nullable = false)
    @Builder.Default
    private boolean ativo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "cnpj", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Cliente> clientes = new ArrayList<>();

    /**
     * Retorna o CNPJ formatado (XX.XXX.XXX/XXXX-XX).
     */
    public String getCnpjFormatado() {
        if (cnpj == null || cnpj.length() != 14) {
            return cnpj;
        }
        String numerico = cnpj.replaceAll("[^0-9]", "");
        return String.format("%s.%s.%s/%s-%s",
                numerico.substring(0, 2),
                numerico.substring(2, 5),
                numerico.substring(5, 8),
                numerico.substring(8, 12),
                numerico.substring(12, 14));
    }
}
