-- V5: Criação da tabela de receitas
-- Autor: Sistema
-- Data: 2024

CREATE TABLE receitas (
    id BIGSERIAL PRIMARY KEY,
    cnpj_id BIGINT NOT NULL REFERENCES cnpjs(id) ON DELETE CASCADE,
    cliente_id BIGINT REFERENCES clientes(id) ON DELETE SET NULL,
    valor DECIMAL(15,2) NOT NULL,
    data DATE NOT NULL,
    descricao VARCHAR(500),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP
);

-- Índices
CREATE INDEX idx_receitas_cnpj ON receitas(cnpj_id);
CREATE INDEX idx_receitas_cnpj_ativo ON receitas(cnpj_id, ativo);
CREATE INDEX idx_receitas_cnpj_data ON receitas(cnpj_id, data);
CREATE INDEX idx_receitas_cliente ON receitas(cliente_id);

COMMENT ON TABLE receitas IS 'Tabela de receitas/faturamento dos CNPJs';
