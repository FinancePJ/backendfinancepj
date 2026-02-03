-- V7: Criação da tabela de notas fiscais
-- Autor: Sistema
-- Data: 2024

CREATE TABLE notas_fiscais (
    id BIGSERIAL PRIMARY KEY,
    cnpj_id BIGINT NOT NULL REFERENCES cnpjs(id) ON DELETE CASCADE,
    empresa_contratante VARCHAR(200) NOT NULL,
    valor DECIMAL(15,2) NOT NULL,
    data_emissao DATE NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    condicoes VARCHAR(1000),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP
);

-- Índices
CREATE INDEX idx_notas_fiscais_cnpj ON notas_fiscais(cnpj_id);
CREATE INDEX idx_notas_fiscais_cnpj_ativo ON notas_fiscais(cnpj_id, ativo);
CREATE INDEX idx_notas_fiscais_cnpj_data ON notas_fiscais(cnpj_id, data_emissao);
CREATE INDEX idx_notas_fiscais_tipo ON notas_fiscais(tipo);

COMMENT ON TABLE notas_fiscais IS 'Tabela de registro manual de notas fiscais';
COMMENT ON COLUMN notas_fiscais.tipo IS 'Tipo: EMITIDA ou RECEBIDA';
