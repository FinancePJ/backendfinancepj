package com.cnpjmanager.domain.enums;

/**
 * Tipos de CNPJ suportados pelo sistema.
 */
public enum TipoCnpj {
    MEI("Microempreendedor Individual"),
    MICROEMPRESA("Microempresa"),
    EPP("Empresa de Pequeno Porte"),
    OUTROS("Outros");

    private final String descricao;

    TipoCnpj(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
