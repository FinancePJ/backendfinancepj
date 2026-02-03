-- V1: Criação da tabela de usuários
-- Autor: Sistema
-- Data: 2024

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP
);

-- Índice para busca por email
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_email_ativo ON users(email, ativo);

COMMENT ON TABLE users IS 'Tabela de usuários do sistema';
COMMENT ON COLUMN users.role IS 'Role do usuário: USER ou ADMIN';
