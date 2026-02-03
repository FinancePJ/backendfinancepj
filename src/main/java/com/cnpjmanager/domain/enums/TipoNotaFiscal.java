package com.cnpjmanager.domain.enums;

/**
 * Tipos de nota fiscal.
 */
public enum TipoNotaFiscal {
    EMITIDA("Nota Fiscal Emitida"),
    RECEBIDA("Nota Fiscal Recebida");

    private final String descricao;

    TipoNotaFiscal(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
