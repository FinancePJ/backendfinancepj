-- V4: Criação da tabela de clientes
-- Autor: Sistema
-- Data: 2024

CREATE TABLE clientes (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    documento VARCHAR(18),
    email VARCHAR(150),
    telefone VARCHAR(20),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    cnpj_id BIGINT NOT NULL REFERENCES cnpjs(id) ON DELETE CASCADE,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP
);

-- Índices
CREATE INDEX idx_clientes_cnpj ON clientes(cnpj_id);
CREATE INDEX idx_clientes_cnpj_ativo ON clientes(cnpj_id, ativo);
CREATE INDEX idx_clientes_documento ON clientes(documento);

COMMENT ON TABLE clientes IS 'Tabela de clientes vinculados a CNPJs';
COMMENT ON COLUMN clientes.documento IS 'CPF ou CNPJ do cliente';
