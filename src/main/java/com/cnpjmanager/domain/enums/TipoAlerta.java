package com.cnpjmanager.domain.enums;

/**
 * Tipos de alertas do sistema.
 */
public enum TipoAlerta {
    LIMITE_80("Alerta de 80% do limite atingido"),
    LIMITE_90("Alerta de 90% do limite atingido"),
    LIMITE_100("Alerta de 100% do limite atingido");

    private final String descricao;

    TipoAlerta(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
