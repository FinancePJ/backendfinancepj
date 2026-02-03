-- V8: Criação da tabela de alertas
-- Autor: Sistema
-- Data: 2024

CREATE TABLE alertas (
    id BIGSERIAL PRIMARY KEY,
    cnpj_id BIGINT NOT NULL REFERENCES cnpjs(id) ON DELETE CASCADE,
    tipo VARCHAR(20) NOT NULL,
    mensagem VARCHAR(500) NOT NULL,
    faturamento_atual DECIMAL(15,2),
    limite_anual DECIMAL(15,2),
    percentual_utilizado DECIMAL(5,2),
    lido BOOLEAN NOT NULL DEFAULT FALSE,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP
);

-- Índices
CREATE INDEX idx_alertas_cnpj ON alertas(cnpj_id);
CREATE INDEX idx_alertas_cnpj_ativo ON alertas(cnpj_id, ativo);
CREATE INDEX idx_alertas_cnpj_lido ON alertas(cnpj_id, lido, ativo);
CREATE INDEX idx_alertas_tipo ON alertas(tipo);

COMMENT ON TABLE alertas IS 'Tabela de alertas de limite de faturamento';
COMMENT ON COLUMN alertas.tipo IS 'Tipo: LIMITE_80, LIMITE_90, LIMITE_100';
