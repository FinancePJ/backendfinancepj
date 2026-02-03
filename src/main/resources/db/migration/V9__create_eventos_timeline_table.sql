-- V9: Criação da tabela de eventos da timeline
-- Autor: Sistema
-- Data: 2024

CREATE TABLE eventos_timeline (
    id BIGSERIAL PRIMARY KEY,
    cnpj_id BIGINT NOT NULL REFERENCES cnpjs(id) ON DELETE CASCADE,
    tipo VARCHAR(30) NOT NULL,
    descricao VARCHAR(500) NOT NULL,
    valor DECIMAL(15,2),
    entidade_id BIGINT,
    entidade_tipo VARCHAR(50),
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP
);

-- Índices
CREATE INDEX idx_eventos_timeline_cnpj ON eventos_timeline(cnpj_id);
CREATE INDEX idx_eventos_timeline_cnpj_data ON eventos_timeline(cnpj_id, criado_em DESC);
CREATE INDEX idx_eventos_timeline_tipo ON eventos_timeline(tipo);

COMMENT ON TABLE eventos_timeline IS 'Tabela de eventos da timeline contábil';
COMMENT ON COLUMN eventos_timeline.tipo IS 'Tipos: RECEITA_CRIADA, DESPESA_CRIADA, NOTA_FISCAL_REGISTRADA, ALERTA_GERADO, SIMULACAO_REALIZADA, CNPJ_CRIADO, CLIENTE_CRIADO';
