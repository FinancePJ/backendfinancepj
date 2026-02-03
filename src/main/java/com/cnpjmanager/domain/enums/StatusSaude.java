package com.cnpjmanager.domain.enums;

/**
 * Status de saúde do CNPJ baseado no score.
 */
public enum StatusSaude {
    VERDE("Situação saudável - Score acima de 70"),
    AMARELO("Atenção necessária - Score entre 40 e 70"),
    VERMELHO("Situação crítica - Score abaixo de 40");

    private final String descricao;

    StatusSaude(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public static StatusSaude fromScore(int score) {
        if (score >= 70) {
            return VERDE;
        } else if (score >= 40) {
            return AMARELO;
        } else {
            return VERMELHO;
        }
    }
}
