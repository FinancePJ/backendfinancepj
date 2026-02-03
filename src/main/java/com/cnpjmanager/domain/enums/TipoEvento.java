package com.cnpjmanager.domain.enums;

/**
 * Tipos de eventos para a timeline contábil.
 */
public enum TipoEvento {
    RECEITA_CRIADA("Receita registrada"),
    DESPESA_CRIADA("Despesa registrada"),
    NOTA_FISCAL_REGISTRADA("Nota fiscal registrada"),
    ALERTA_GERADO("Alerta gerado"),
    SIMULACAO_REALIZADA("Simulação de impostos realizada"),
    CNPJ_CRIADO("CNPJ cadastrado"),
    CLIENTE_CRIADO("Cliente cadastrado");

    private final String descricao;

    TipoEvento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
