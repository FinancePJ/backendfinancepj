package com.cnpjmanager.domain.enums;

/**
 * Roles de usuário do sistema.
 */
public enum Role {
    USER("Usuário padrão"),
    ADMIN("Administrador");

    private final String descricao;

    Role(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
