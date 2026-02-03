-- V3: Criação da tabela de CNPJs
-- Autor: Sistema
-- Data: 2024

CREATE TABLE cnpjs (
    id BIGSERIAL PRIMARY KEY,
    razao_social VARCHAR(200) NOT NULL,
    nome_fantasia VARCHAR(200),
    cnpj VARCHAR(18) NOT NULL,
    tipo_cnpj VARCHAR(20) NOT NULL,
    regime_tributario VARCHAR(20) NOT NULL,
    data_abertura DATE,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP,
    CONSTRAINT uk_cnpj_user UNIQUE (cnpj, user_id)
);

-- Índices
CREATE INDEX idx_cnpjs_user ON cnpjs(user_id);
CREATE INDEX idx_cnpjs_user_ativo ON cnpjs(user_id, ativo);
CREATE INDEX idx_cnpjs_cnpj ON cnpjs(cnpj);

COMMENT ON TABLE cnpjs IS 'Tabela de CNPJs vinculados aos usuários';
COMMENT ON COLUMN cnpjs.tipo_cnpj IS 'Tipo: MEI, MICROEMPRESA, EPP, OUTROS';
COMMENT ON COLUMN cnpjs.regime_tributario IS 'Regime: MEI, SIMPLES';
