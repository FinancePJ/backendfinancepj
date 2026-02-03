package com.cnpjmanager.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * DTO para resposta de dados do cliente.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteResponse {

    private Long id;
    private String nome;
    private String documento;
    private String email;
    private String telefone;
    private boolean ativo;
    private Long cnpjId;
    private LocalDateTime criadoEm;
}
