# CNPJ Manager - Backend API

Sistema de gerenciamento de CNPJs para MEIs e pequenas empresas. Backend desenvolvido em Java com Spring Boot, seguindo arquitetura em camadas e boas práticas de desenvolvimento.

## Índice

- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Configuração](#configuração)
- [Conexão com Supabase](#conexão-com-supabase)
- [Execução](#execução)
- [Endpoints da API](#endpoints-da-api)
- [Exemplos de Requisições](#exemplos-de-requisições)

## Tecnologias

- **Java 17+**
- **Spring Boot 3.2**
- **Spring Web** - APIs REST
- **Spring Data JPA** - Persistência
- **Spring Security** - Autenticação e Autorização
- **JWT** - Access Token + Refresh Token
- **PostgreSQL** - Banco de dados (Supabase)
- **Flyway** - Migrações de banco
- **Maven** - Gerenciamento de dependências
- **Docker** - Containerização
- **JUnit 5** - Testes unitários

## Arquitetura

Arquitetura em camadas organizada por domínio:

```
src/main/java/com/cnpjmanager/
├── auth/           # Autenticação (login, registro, tokens)
├── user/           # Gestão de usuários
├── cnpj/           # Gestão de CNPJs
├── client/         # Clientes
├── revenue/        # Receitas/Faturamento
├── expense/        # Despesas
├── invoice/        # Notas Fiscais
├── tax/            # Simulador de Impostos
├── alert/          # Alertas de Limite
├── timeline/       # Timeline Contábil
├── config/         # Configurações
├── security/       # Segurança JWT
├── exception/      # Tratamento de exceções
└── domain/         # Entidades base e enums
```

Cada domínio contém:
- `entity/` - Entidades JPA
- `dto/` - Data Transfer Objects
- `repository/` - Repositórios
- `service/` - Lógica de negócio
- `controller/` - Endpoints REST

## Configuração

### Variáveis de Ambiente

Configure as seguintes variáveis de ambiente:

```bash
# Banco de dados (Supabase)
DATABASE_URL=jdbc:postgresql://db.xxxxxxxxxxxx.supabase.co:5432/postgres
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=sua-senha-supabase

# JWT
JWT_SECRET=sua-chave-secreta-256-bits-minimo
JWT_ACCESS_EXPIRATION=900000        # 15 minutos
JWT_REFRESH_EXPIRATION=604800000    # 7 dias

# Impostos (opcional)
MEI_DAS_FIXO=71.60
MEI_LIMITE_ANUAL=81000.00
SIMPLES_LIMITE_ANUAL=4800000.00
```

## Conexão com Supabase

### Passo 1: Criar Projeto no Supabase

1. Acesse [supabase.com](https://supabase.com) e crie uma conta
2. Crie um novo projeto
3. Anote a senha do banco de dados

### Passo 2: Obter String de Conexão

1. No painel do Supabase, vá em **Settings > Database**
2. Copie a **Connection String** (URI)
3. O formato será: `postgresql://postgres:[PASSWORD]@db.[PROJECT-REF].supabase.co:5432/postgres`

### Passo 3: Configurar no Projeto

Converta para o formato JDBC:

```
jdbc:postgresql://db.[PROJECT-REF].supabase.co:5432/postgres
```

Configure as variáveis:

```bash
DATABASE_URL=jdbc:postgresql://db.xxxxxxxxxxxx.supabase.co:5432/postgres
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=sua-senha-do-projeto
```

### Passo 4: Configurar SSL (Produção)

Para produção, adicione ao `application.yml`:

```yaml
spring:
  datasource:
    url: ${DATABASE_URL}?sslmode=require
```

## Execução

### Desenvolvimento Local

```bash
# Compilar o projeto
mvn clean install

# Executar
mvn spring-boot:run
```

### Docker

```bash
# Build e execução
docker-compose up --build

# Apenas o banco local (sem Supabase)
docker-compose up db
```

### Produção

```bash
# Build
mvn clean package -DskipTests

# Executar JAR
java -jar target/cnpj-manager-1.0.0.jar
```

## Endpoints da API

### Autenticação

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/auth/register` | Cadastro de usuário |
| POST | `/api/auth/login` | Login |
| POST | `/api/auth/refresh` | Renovar token |
| POST | `/api/auth/logout` | Logout |

### Usuários

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/users/me` | Dados do usuário |
| PUT | `/api/users/me` | Atualizar usuário |
| DELETE | `/api/users/me` | Desativar conta |

### CNPJs

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/cnpjs` | Criar CNPJ |
| GET | `/api/cnpjs` | Listar CNPJs (paginado) |
| GET | `/api/cnpjs/all` | Listar todos |
| GET | `/api/cnpjs/{id}` | Buscar por ID |
| PUT | `/api/cnpjs/{id}` | Atualizar |
| DELETE | `/api/cnpjs/{id}` | Excluir |
| GET | `/api/cnpjs/{id}/saude` | Score de saúde |

### Clientes

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/cnpjs/{cnpjId}/clientes` | Criar cliente |
| GET | `/api/cnpjs/{cnpjId}/clientes` | Listar clientes |
| GET | `/api/cnpjs/{cnpjId}/clientes/{id}` | Buscar cliente |
| PUT | `/api/cnpjs/{cnpjId}/clientes/{id}` | Atualizar |
| DELETE | `/api/cnpjs/{cnpjId}/clientes/{id}` | Excluir |

### Receitas

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/cnpjs/{cnpjId}/receitas` | Criar receita |
| GET | `/api/cnpjs/{cnpjId}/receitas` | Listar receitas |
| GET | `/api/cnpjs/{cnpjId}/receitas/periodo` | Listar por período |
| GET | `/api/cnpjs/{cnpjId}/receitas/resumo` | Resumo mensal/anual |
| PUT | `/api/cnpjs/{cnpjId}/receitas/{id}` | Atualizar |
| DELETE | `/api/cnpjs/{cnpjId}/receitas/{id}` | Excluir |

### Despesas

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/cnpjs/{cnpjId}/despesas` | Criar despesa |
| GET | `/api/cnpjs/{cnpjId}/despesas` | Listar despesas |
| GET | `/api/cnpjs/{cnpjId}/despesas/periodo` | Listar por período |
| GET | `/api/cnpjs/{cnpjId}/despesas/resumo` | Resumo mensal/anual |
| GET | `/api/cnpjs/{cnpjId}/despesas/comparativo` | Comparativo receita x despesa |
| PUT | `/api/cnpjs/{cnpjId}/despesas/{id}` | Atualizar |
| DELETE | `/api/cnpjs/{cnpjId}/despesas/{id}` | Excluir |

### Notas Fiscais

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/cnpjs/{cnpjId}/notas-fiscais` | Registrar NF |
| GET | `/api/cnpjs/{cnpjId}/notas-fiscais` | Listar NFs |
| GET | `/api/cnpjs/{cnpjId}/notas-fiscais/tipo/{tipo}` | Listar por tipo |
| PUT | `/api/cnpjs/{cnpjId}/notas-fiscais/{id}` | Atualizar |
| DELETE | `/api/cnpjs/{cnpjId}/notas-fiscais/{id}` | Excluir |

### Impostos

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/cnpjs/{cnpjId}/impostos/simular` | Simular impostos |

### Alertas

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/cnpjs/{cnpjId}/alertas` | Listar alertas |
| GET | `/api/cnpjs/{cnpjId}/alertas/nao-lidos` | Alertas não lidos |
| GET | `/api/cnpjs/{cnpjId}/alertas/count` | Contar não lidos |
| PUT | `/api/cnpjs/{cnpjId}/alertas/{id}/lido` | Marcar como lido |
| PUT | `/api/cnpjs/{cnpjId}/alertas/marcar-todos-lidos` | Marcar todos |

### Timeline

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/cnpjs/{cnpjId}/timeline` | Listar eventos |
| GET | `/api/cnpjs/{cnpjId}/timeline/periodo` | Eventos por período |
| GET | `/api/cnpjs/{cnpjId}/timeline/tipo/{tipo}` | Eventos por tipo |

## Exemplos de Requisições

### Registro de Usuário

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "João Silva",
    "email": "joao@email.com",
    "senha": "senha123"
  }'
```

**Resposta:**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
  "tipo": "Bearer",
  "expiresIn": 900,
  "usuario": {
    "id": 1,
    "nome": "João Silva",
    "email": "joao@email.com",
    "role": "USER"
  }
}
```

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "joao@email.com",
    "senha": "senha123"
  }'
```

### Criar CNPJ

```bash
curl -X POST http://localhost:8080/api/cnpjs \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "razaoSocial": "João Silva MEI",
    "nomeFantasia": "JS Consultoria",
    "cnpj": "12.345.678/0001-90",
    "tipoCnpj": "MEI",
    "regimeTributario": "MEI",
    "dataAbertura": "2023-01-15"
  }'
```

**Resposta:**

```json
{
  "id": 1,
  "razaoSocial": "João Silva MEI",
  "nomeFantasia": "JS Consultoria",
  "cnpj": "12345678000190",
  "cnpjFormatado": "12.345.678/0001-90",
  "tipoCnpj": "MEI",
  "regimeTributario": "MEI",
  "dataAbertura": "2023-01-15",
  "ativo": true,
  "criadoEm": "2024-01-20T10:30:00"
}
```

### Registrar Receita

```bash
curl -X POST http://localhost:8080/api/cnpjs/1/receitas \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "valor": 5000.00,
    "data": "2024-01-15",
    "descricao": "Consultoria para empresa X",
    "clienteId": 1
  }'
```

### Simular Impostos

```bash
curl -X POST http://localhost:8080/api/cnpjs/1/impostos/simular \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "ano": 2024,
    "mes": 6
  }'
```

**Resposta (MEI):**

```json
{
  "cnpjId": 1,
  "regimeTributario": "MEI",
  "ano": 2024,
  "mes": 6,
  "faturamentoMensal": 5000.00,
  "faturamentoAnual": 45000.00,
  "despesasAnuais": 8000.00,
  "impostoMensal": 71.60,
  "impostoAnual": 859.20,
  "aliquotaEfetiva": 1.91,
  "dasFixoMensal": 71.60,
  "limiteAnual": 81000.00,
  "percentualLimiteUtilizado": 55.56,
  "proximoDoLimite": false,
  "observacoes": "MEI paga DAS fixo mensal de R$ 71.60, independente do faturamento."
}
```

### Consultar Saúde do CNPJ

```bash
curl -X GET http://localhost:8080/api/cnpjs/1/saude \
  -H "Authorization: Bearer {token}"
```

**Resposta:**

```json
{
  "cnpjId": 1,
  "score": 85,
  "status": "VERDE",
  "statusDescricao": "Situação saudável - Score acima de 70",
  "percentualLimiteUtilizado": 55.56,
  "pontuacaoLimite": 40,
  "relacaoReceitaDespesa": 17.78,
  "pontuacaoRelacao": 35,
  "mesesComFaturamento": 6,
  "pontuacaoRegularidade": 25,
  "alertasNaoLidos": 0,
  "recomendacoes": [
    "Continue mantendo boas práticas de gestão financeira!"
  ]
}
```

## Testes

```bash
# Executar todos os testes
mvn test

# Executar testes com relatório de cobertura
mvn test jacoco:report
```

## Licença

Este projeto foi desenvolvido como MVP para gerenciamento de CNPJs.
