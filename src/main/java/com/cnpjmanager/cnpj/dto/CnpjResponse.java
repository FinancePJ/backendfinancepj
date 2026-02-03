package com.cnpjmanager.cnpj.dto;

import com.cnpjmanager.domain.enums.RegimeTributario;
import com.cnpjmanager.domain.enums.TipoCnpj;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO para resposta de dados do CNPJ.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CnpjResponse {

    private Long id;
    private String razaoSocial;
    private String nomeFantasia;
    private String cnpj;
    private String cnpjFormatado;
    private TipoCnpj tipoCnpj;
    private RegimeTributario regimeTributario;
    private LocalDate dataAbertura;
    private boolean ativo;
    private LocalDateTime criadoEm;
}
