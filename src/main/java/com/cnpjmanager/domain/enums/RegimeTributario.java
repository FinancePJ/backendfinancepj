package com.cnpjmanager.domain.enums;

/**
 * Regimes tributários suportados pelo sistema.
 */
public enum RegimeTributario {
    MEI("Microempreendedor Individual - Simples Nacional"),
    SIMPLES("Simples Nacional");

    private final String descricao;

    RegimeTributario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
