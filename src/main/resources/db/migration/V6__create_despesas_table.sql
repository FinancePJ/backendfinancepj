-- V6: Criação da tabela de despesas
-- Autor: Sistema
-- Data: 2024

CREATE TABLE despesas (
    id BIGSERIAL PRIMARY KEY,
    cnpj_id BIGINT NOT NULL REFERENCES cnpjs(id) ON DELETE CASCADE,
    categoria VARCHAR(30) NOT NULL,
    valor DECIMAL(15,2) NOT NULL,
    data DATE NOT NULL,
    descricao VARCHAR(500),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP
);

-- Índices
CREATE INDEX idx_despesas_cnpj ON despesas(cnpj_id);
CREATE INDEX idx_despesas_cnpj_ativo ON despesas(cnpj_id, ativo);
CREATE INDEX idx_despesas_cnpj_data ON despesas(cnpj_id, data);
CREATE INDEX idx_despesas_categoria ON despesas(categoria);

COMMENT ON TABLE despesas IS 'Tabela de despesas/gastos dos CNPJs';
COMMENT ON COLUMN despesas.categoria IS 'Categorias: ALUGUEL, INTERNET, MARKETING, IMPOSTO, SALARIO, EQUIPAMENTO, SERVICO, MATERIAL, TRANSPORTE, OUTROS';
