package com.cnpjmanager.domain.enums;

/**
 * Categorias de despesas disponíveis.
 */
public enum CategoriasDespesa {
    ALUGUEL("Aluguel"),
    INTERNET("Internet"),
    MARKETING("Marketing"),
    IMPOSTO("Impostos"),
    SALARIO("Salários"),
    EQUIPAMENTO("Equipamentos"),
    SERVICO("Serviços"),
    MATERIAL("Materiais"),
    TRANSPORTE("Transporte"),
    OUTROS("Outros");

    private final String descricao;

    CategoriasDespesa(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
