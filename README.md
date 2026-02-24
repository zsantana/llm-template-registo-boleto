# API de Registro de Boletos Bancários

API REST para cadastro e gestão de boletos bancários, construída com Spring Boot, Java 21 e banco em memória H2.

## Sumário

- [Visão geral](#visão-geral)
- [Tecnologias utilizadas](#tecnologias-utilizadas)
- [Arquitetura do projeto](#arquitetura-do-projeto)
- [Como executar o projeto](#como-executar-o-projeto)
- [Configurações da aplicação](#configurações-da-aplicação)
- [Documentação da API (Swagger)](#documentação-da-api-swagger)
- [Modelo de dados](#modelo-de-dados)
- [Estados e regras de transição](#estados-e-regras-de-transição)
- [Validações de entrada](#validações-de-entrada)
- [Endpoints](#endpoints)
- [Tratamento de erros](#tratamento-de-erros)
- [Exemplos completos com cURL](#exemplos-completos-com-curl)
- [Testes](#testes)
- [Estrutura de pastas](#estrutura-de-pastas)
- [Observações importantes](#observações-importantes)
- [Melhorias futuras](#melhorias-futuras)

## Visão geral

A API permite:

- Registrar um boleto
- Buscar boleto por ID
- Buscar boleto por código de barras
- Listar boletos (todos, por status ou por documento do pagador)
- Alterar status do boleto para **PAGO** (baixa)
- Alterar status do boleto para **CANCELADO**

## Tecnologias utilizadas

- **Java 21**
- **Spring Boot 3.3.0**
- **Spring Web**
- **Spring Data JPA**
- **Spring Validation (Jakarta Validation)**
- **H2 Database** (em memória, para desenvolvimento)
- **Lombok**
- **Springdoc OpenAPI** (Swagger UI)
- **Maven**

## Arquitetura do projeto

A aplicação segue uma arquitetura em camadas:

- **Controller**: expõe os endpoints HTTP
- **Service**: concentra regras de negócio
- **Repository**: acesso aos dados via JPA
- **Model (Entity)**: representação persistida de boleto
- **DTOs**: contratos de entrada (`BoletoRequest`) e saída (`BoletoResponse`)
- **Exception Handler**: padronização das respostas de erro com `ProblemDetail`

## Como executar o projeto

### Pré-requisitos

- JDK 21
- Maven 3.9+

### 1) Clonar o projeto

```bash
git clone <url-do-repositorio>
cd boleto-bancario
```

### 2) Subir a aplicação

```bash
./mvnw spring-boot:run
```

Se não usar Maven Wrapper:

```bash
mvn spring-boot:run
```

### 3) Acessar a aplicação

- API base URL: `http://localhost:8080/api/v1/boletos`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- H2 Console: `http://localhost:8080/h2-console`

## Configurações da aplicação

As principais configurações estão em `src/main/resources/application.properties`:

- Porta: `8080`
- Banco: `jdbc:h2:mem:boletodb`
- Usuário H2: `sa`
- Senha H2: *(vazia)*
- `spring.jpa.hibernate.ddl-auto=update`
- `spring.jpa.show-sql=true`
- Console H2 habilitado em `/h2-console`

## Documentação da API (Swagger)

Com a aplicação em execução, abra:

`http://localhost:8080/swagger-ui/index.html`

Lá você poderá:

- Testar todos os endpoints
- Ver schemas dos DTOs
- Explorar códigos de status e contratos de resposta

## Modelo de dados

A entidade `Boleto` contém os campos:

- `id`
- `codigoBarras` (único)
- `linhaDigitavel`
- `valor`
- `dataVencimento`
- `pagadorNome`
- `pagadorDocumento`
- `beneficiarioNome`
- `beneficiarioDocumento`
- `banco`
- `agencia`
- `conta`
- `nossoNumero`
- `status`
- `criadoEm`
- `atualizadoEm`

## Estados e regras de transição

Enum `StatusBoleto`:

- `PENDENTE`
- `REGISTRADO`
- `PAGO`
- `CANCELADO`
- `VENCIDO`

### Regras implementadas

- No registro, o boleto é salvo como `REGISTRADO`
- `baixar` muda status para `PAGO`
- `cancelar` muda status para `CANCELADO`
- Boletos já `PAGO` ou `CANCELADO` **não podem** mudar de status (retorna erro 422)

> Observação: apesar de existir no enum, o status `VENCIDO` não é atualizado automaticamente por rotina/scheduler no estado atual do projeto.

## Validações de entrada

No `BoletoRequest`, as validações são:

- `pagadorNome`: obrigatório
- `pagadorDocumento`: obrigatório, deve ter 11 (CPF) ou 14 (CNPJ) dígitos numéricos
- `beneficiarioNome`: obrigatório
- `beneficiarioDocumento`: obrigatório, deve ter 11 (CPF) ou 14 (CNPJ) dígitos numéricos
- `valor`: obrigatório, mínimo `0.01`
- `dataVencimento`: obrigatória e futura
- `banco`: obrigatório
- `agencia`: obrigatória
- `conta`: obrigatória

## Endpoints

Base path: `/api/v1/boletos`

### 1) Registrar boleto

- **POST** `/api/v1/boletos`
- **Status**: `201 Created`

### 2) Buscar por ID

- **GET** `/api/v1/boletos/{id}`
- **Status**: `200 OK`

### 3) Buscar por código de barras

- **GET** `/api/v1/boletos/codigo-barras/{codigoBarras}`
- **Status**: `200 OK`

### 4) Listar boletos

- **GET** `/api/v1/boletos`
- Filtros opcionais (mutuamente exclusivos na implementação atual):
  - `status` (ex.: `REGISTRADO`, `PAGO`, `CANCELADO`)
  - `pagadorDocumento`

Comportamento:

- Se `status` for enviado, lista por status
- Senão, se `pagadorDocumento` for enviado, lista por documento
- Sem filtros, lista todos

### 5) Baixar boleto (marcar como pago)

- **PATCH** `/api/v1/boletos/{id}/baixar`
- **Status**: `200 OK`

### 6) Cancelar boleto

- **PATCH** `/api/v1/boletos/{id}/cancelar`
- **Status**: `200 OK`

## Tratamento de erros

A API retorna erros padronizados com `ProblemDetail`.

### Mapeamentos atuais

- `BoletoNotFoundException` → **404 Not Found**
- `BoletoJaRegistradoException` → **409 Conflict**
- `MethodArgumentNotValidException` → **400 Bad Request** (com detalhes por campo em `campos`)
- `IllegalStateException` → **422 Unprocessable Entity**

### Exemplo de erro de validação (400)

```json
{
  "type": "about:blank",
  "title": "Erro de validação",
  "status": 400,
  "detail": "Dados inválidos",
  "instance": "/api/v1/boletos",
  "campos": {
    "valor": "Valor mínimo é R$ 0,01",
    "dataVencimento": "Data de vencimento deve ser futura"
  }
}
```

## Exemplos completos com cURL

### 1) Registrar boleto

```bash
curl -X POST "http://localhost:8080/api/v1/boletos" \
  -H "Content-Type: application/json" \
  -d '{
    "pagadorNome": "João da Silva",
    "pagadorDocumento": "12345678901",
    "beneficiarioNome": "Empresa XYZ",
    "beneficiarioDocumento": "12345678000199",
    "valor": 150.75,
    "dataVencimento": "2030-12-31",
    "banco": "341",
    "agencia": "1234",
    "conta": "56789-0"
  }'
```

### 2) Buscar por ID

```bash
curl "http://localhost:8080/api/v1/boletos/1"
```

### 3) Buscar por código de barras

```bash
curl "http://localhost:8080/api/v1/boletos/codigo-barras/341900000000000015075123456789020301231"
```

### 4) Listar todos

```bash
curl "http://localhost:8080/api/v1/boletos"
```

### 5) Listar por status

```bash
curl "http://localhost:8080/api/v1/boletos?status=REGISTRADO"
```

### 6) Listar por documento do pagador

```bash
curl "http://localhost:8080/api/v1/boletos?pagadorDocumento=12345678901"
```

### 7) Baixar boleto

```bash
curl -X PATCH "http://localhost:8080/api/v1/boletos/1/baixar"
```

### 8) Cancelar boleto

```bash
curl -X PATCH "http://localhost:8080/api/v1/boletos/1/cancelar"
```

## Testes

Executar testes unitários/integrados:

```bash
./mvnw test
```

Ou:

```bash
mvn test
```

## Estrutura de pastas

```text
src/main/java/com/boleto/bancario
├── controller
├── dto
├── enums
├── exception
├── model
├── repository
└── service
```

## Observações importantes

- O algoritmo de geração de `codigoBarras` e `linhaDigitavel` é **simplificado** para demonstração.
- Não há cálculo oficial de dígitos verificadores FEBRABAN no estado atual.
- O projeto usa banco em memória (`H2`), portanto os dados são perdidos ao reiniciar a aplicação.

## Melhorias futuras

- Implementar geração de boleto com regras FEBRABAN reais
- Adicionar autenticação/autorização (ex.: JWT + Spring Security)
- Criar testes de integração para todos os fluxos de erro
- Implementar paginação e ordenação nas listagens
- Adicionar persistência em banco relacional externo (PostgreSQL/MySQL)
- Automatizar transição para `VENCIDO`

---

Se quiser, posso também preparar uma versão do README em inglês e adicionar uma seção de **deploy com Docker**.